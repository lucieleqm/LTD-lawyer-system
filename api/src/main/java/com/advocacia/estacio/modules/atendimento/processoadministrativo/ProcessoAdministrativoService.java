package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.atendimento.assistido.AssistidoService;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipeDTO;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipeService;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.PapelCaso;
import com.advocacia.estacio.modules.demanda.DemandaService;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoService;
import com.advocacia.estacio.shared.pagination.Paginacao;
import com.advocacia.estacio.shared.pagination.SliceResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessoAdministrativoService {

    private final ProcessoAdministrativoRepository repository;
    private final AssistidoService assistidoService;
    private final AreaDireitoService areaDireitoService;
    private final AlocacaoEquipeService alocacaoEquipeService;
    private final DemandaService demandaService;
    private final Clock clock;

    @Transactional
    public ProcessoAdministrativoDTO.Response cadastrar(ProcessoAdministrativoDTO.Request req) {
        Assistido assistido = assistidoService.obterAtivoParaVinculo(req.assistidoId());
        AreaDireito area = areaDireitoService.obterAtivaParaVinculo(req.areaDireitoId());

        ProcessoAdministrativo processo =
                ProcessoAdministrativoMapper.toEntity(req, assistido, area);

        // sequencial por último: sequences não são transacionais e falhas anteriores
        // deixariam buracos na numeração
        processo.atribuirNumero(gerarNumero());
        return ProcessoAdministrativoMapper.toResponse(repository.save(processo), AlocacaoEquipeDTO.EquipeAtual.vazia());
    }

    @Transactional(readOnly = true)
    public Page<ProcessoAdministrativoDTO.ListResponse> listar(
            ProcessoAdministrativoDTO.Filtro filtro, Pageable pageable) {

        return repository.findAll(ProcessoAdministrativoSpecs.de(filtro), pageable)
                .map(ProcessoAdministrativoMapper::toListResponse);
    }

    @Transactional(readOnly = true)
    public SliceResponse<ProcessoAdministrativoDTO.Summary> listarOpcoes(String busca, int page) {
        Pageable pageable = Paginacao.opcoes(page, Sort.by("id").descending());
        String termo = (busca == null) ? "" : busca.strip();

        return SliceResponse.de(
                repository.buscarOpcoes(termo, pageable),
                ProcessoAdministrativoMapper::toSummary);
    }

    @Transactional(readOnly = true)
    public ProcessoAdministrativoDTO.Response buscarPorId(Long id) {
        return responder(buscarEntidade(id));
    }

    /**
     * Usado por demanda e processo judicial para vincular a um caso ainda aberto.
     */
    @Transactional(readOnly = true)
    public ProcessoAdministrativo obterAbertoParaVinculo(Long id) {
        ProcessoAdministrativo processo = buscarEntidade(id);
        if (processo.isEncerrado()) {
            throw new RegraDeNegocioException(
                    "Processo administrativo encerrado não pode receber novos vínculos");
        }
        return processo;
    }

    @Transactional
    public ProcessoAdministrativoDTO.Response atualizar(
            Long id, ProcessoAdministrativoDTO.UpdateRequest req) {
        ProcessoAdministrativo processo = buscarEntidade(id);

        // só valida "ativa" se a área mudou, para não bloquear a edição de casos
        // cuja área foi desativada depois
        AreaDireito area = processo.getAreaDireito();
        if (!area.getId().equals(req.areaDireitoId())) {
            area = areaDireitoService.obterAtivaParaVinculo(req.areaDireitoId());
        }

        processo.atualizar(req.titulo().strip(), textoOuNulo(req.descricao()), area);
        return responder(processo);
    }

    // ------------------------------------------------------------------
    // Ciclo de vida
    // ------------------------------------------------------------------

    @Transactional
    public ProcessoAdministrativoDTO.Response iniciarAndamento(Long id) {
        ProcessoAdministrativo processo = buscarEntidade(id);

        // a triagem pode acontecer sem equipe, mas o caso só anda com um professor responsável
        if (!alocacaoEquipeService.possuiVigente(id, PapelCaso.PROFESSOR)) {
            throw new RegraDeNegocioException(
                    "Aloque um professor responsável antes de iniciar o andamento");
        }

        processo.iniciarAndamento();
        return responder(processo);
    }

    @Transactional
    public ProcessoAdministrativoDTO.Response encerrar(
            Long id, ProcessoAdministrativoDTO.EncerramentoRequest req) {
        ProcessoAdministrativo processo = buscarEntidade(id);

//        if (demandaService.possuiDemandaEmAberto(id)) {
//            throw new RegraDeNegocioException(
//                    "Existem demandas em aberto neste processo. Conclua ou cancele antes de encerrar.");
//        }

        processo.encerrar(req.motivo(), req.observacao());
        return responder(processo);
    }

    @Transactional
    public ProcessoAdministrativoDTO.Response reabrir(Long id) {
        ProcessoAdministrativo processo = buscarEntidade(id);
        processo.reabrir();
        return responder(processo);
    }


    // ------------------------------------------------------------------
    // Equipe do caso (delegado ao serviço próprio)
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<AlocacaoEquipeDTO.Response> listarAlocacoes(Long id) {
        buscarEntidade(id); // garante 404 se o processo não existe
        return alocacaoEquipeService.listarPorProcesso(id);
    }

    @Transactional
    public AlocacaoEquipeDTO.Response alocar(Long id, AlocacaoEquipeDTO.Request req) {
        ProcessoAdministrativo processo = obterAbertoParaVinculo(id);
        return alocacaoEquipeService.alocar(processo, req);
    }


    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    /** Compõe a response com a equipe vigente (uma query) em qualquer operação que devolve o caso. */
    private ProcessoAdministrativoDTO.Response responder(ProcessoAdministrativo processo) {
        return ProcessoAdministrativoMapper.toResponse(
                processo, alocacaoEquipeService.equipeAtual(processo.getId()));
    }

    private ProcessoAdministrativo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Processo administrativo não encontrado"));
    }

    private String gerarNumero() {
        long sequencial = repository.obterProximoSequencial();
        return String.format("%d/%04d", Year.now(clock).getValue(), sequencial);
    }

    private String textoOuNulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }
}
