package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.infra.exceptions.ConflitoDeDadosException;
import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.infra.security.AuthorizationUtils;
import com.advocacia.estacio.infra.security.SecurityUtils;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativoService;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoService;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgadorService;
import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.membros.advogado.AdvogadoService;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.atendimento.assistido.AssistidoService;
import com.advocacia.estacio.modules.membros.estagiario.Estagiario;
import com.advocacia.estacio.modules.membros.estagiario.EstagiarioService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessoJudicialService {

    private final ProcessoJudicialRepository repository;
    private final ProcessoAdministrativoService processoAdministrativoService;
    private final AreaDireitoService areaDireitoService;
    private final OrgaoJulgadorService orgaoJulgadorService;
    private final SecurityUtils securityUtils;
    private final AuthorizationUtils authz;

    /**
     * Processo que já existia quando o assistido chegou ao núcleo.
     */
    @Transactional
    public ProcessoJudicialDTO.Response cadastrar(ProcessoJudicialDTO.CreateRequest req) {
        ProcessoAdministrativo caso =
                processoAdministrativoService.obterAbertoParaVinculo(req.processoAdministrativoId());

        ProcessoJudicial processo = criar(caso, req.numeroPje(), req.areaDireitoId(),
                req.orgaoJulgadorId(), req.dataDistribuicao(), req.assunto());
        processo.substituirPartes(ProcessoJudicialMapper.toPartes(req.partes()));

        return ProcessoJudicialMapper.toResponse(processo);
    }

    /**
     * Usado pelo {@code DemandaService} ao protocolar uma petição inicial. Recebe tipos simples
     * para o judicial não conhecer {@code Demanda}.
     */
    @Transactional
    public ProcessoJudicial criarAPartirDeDemanda(ProcessoAdministrativo caso, String numeroPje,
                                                  Long areaDireitoId, Long orgaoJulgadorId,
                                                  LocalDate dataDistribuicao) {
        return criar(caso, numeroPje, areaDireitoId, orgaoJulgadorId, dataDistribuicao, null);
    }

    // ------------------------------------------------------------------
    // Consulta
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<ProcessoJudicialDTO.ListResponse> listar(ProcessoJudicialDTO.Filtro filtro, Pageable pageable) {
        return repository.findAll(ProcessoJudicialSpecs.de(filtro), pageable)
                .map(ProcessoJudicialMapper::toListResponse);
    }

    @Transactional(readOnly = true)
    public ProcessoJudicialDTO.Response buscarPorId(Long id) {
        return ProcessoJudicialMapper.toResponse(buscarEntidade(id));
    }

    /** Para quem precisa da entidade (ex.: registrar movimentação). */
    @Transactional(readOnly = true)
    public ProcessoJudicial obterEntidade(Long id) {
        return buscarEntidade(id);
    }

    /** Vincular uma demanda: o processo precisa pertencer ao mesmo caso (processo administrativo) da demanda. */
    @Transactional(readOnly = true)
    public ProcessoJudicial obterParaVinculo(Long id, Long processoAdministrativoId) {
        ProcessoJudicial processo = buscarEntidade(id);
        if (!processo.getProcessoAdministrativo().getId().equals(processoAdministrativoId)) {
            throw new RegraDeNegocioException("O processo judicial pertence a outro caso");
        }
        return processo;
    }

    // ------------------------------------------------------------------
    // Alterações
    // ------------------------------------------------------------------

    @Transactional
    public ProcessoJudicialDTO.Response atualizar(Long id, ProcessoJudicialDTO.UpdateRequest req) {
        ProcessoJudicial processo = buscarEntidade(id);

        String numeroPje = req.numeroPje().strip();
        if (repository.existsByNumeroPjeAndIdNot(numeroPje, id)) {
            throw new ConflitoDeDadosException("Já existe um processo judicial com este número do PJe");
        }

        // só valida "ativo" se mudou, para não bloquear a edição de processos antigos
        AreaDireito area = processo.getAreaDireito();
        if (!area.getId().equals(req.areaDireitoId())) {
            area = areaDireitoService.obterAtivaParaVinculo(req.areaDireitoId());
        }
        OrgaoJulgador orgao = processo.getOrgaoJulgador();
        if (!orgao.getId().equals(req.orgaoJulgadorId())) {
            orgao = orgaoJulgadorService.obterAtivoParaVinculo(req.orgaoJulgadorId());
        }

        processo.atualizarDadosProcessuais(numeroPje, area, orgao, req.dataDistribuicao(),
                textoOuNulo(req.assunto()));
        if (req.partes() != null) {
            processo.substituirPartes(ProcessoJudicialMapper.toPartes(req.partes()));
        }
        return ProcessoJudicialMapper.toResponse(processo);
    }

    @Transactional
    public ProcessoJudicialDTO.Response alterarStatus(Long id, ProcessoJudicialDTO.StatusRequest req) {
        ProcessoJudicial processo = buscarEntidade(id);
        processo.alterarStatus(req.status());
        return ProcessoJudicialMapper.toResponse(processo);
    }

    // ----------- MÉTODOS PRIVADOS AUXILIARES ----------------

    private ProcessoJudicial criar(ProcessoAdministrativo caso, String numeroPje, Long areaDireitoId,
                                   Long orgaoJulgadorId, LocalDate dataDistribuicao, String assunto) {
        String numero = numeroPje.strip();
        if (repository.existsByNumeroPje(numero)) {
            throw new ConflitoDeDadosException("Já existe um processo judicial com este número do PJe");
        }
        AreaDireito area = areaDireitoService.obterAtivaParaVinculo(areaDireitoId);
        OrgaoJulgador orgao = orgaoJulgadorService.obterAtivoParaVinculo(orgaoJulgadorId);

        return repository.save(ProcessoJudicial.builder()
                .numeroPje(numero)
                .processoAdministrativo(caso)
                .areaDireito(area)
                .orgaoJulgador(orgao)
                .dataDistribuicao(dataDistribuicao)
                .assunto(textoOuNulo(assunto))
                .build());
    }

    private ProcessoJudicial buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Processo judicial não encontrado"));
    }

    private String textoOuNulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }
}
