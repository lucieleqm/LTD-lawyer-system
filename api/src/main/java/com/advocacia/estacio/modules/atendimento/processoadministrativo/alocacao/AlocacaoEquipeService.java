package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;


import com.advocacia.estacio.infra.exceptions.ConflitoDeDadosException;
import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.StatusProcessoAdministrativo;
import com.advocacia.estacio.modules.demanda.DemandaService;
import com.advocacia.estacio.modules.membros.advogado.AdvogadoService;
import com.advocacia.estacio.modules.membros.professor.ProfessorService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlocacaoEquipeService {

    private final AlocacaoEquipeRepository repository;
    private final ProfessorService professorService;
    private final AdvogadoService advogadoService;
    private final DemandaService demandaService;
    private final Clock clock;

    @Transactional(readOnly = true)
    public boolean possuiVigente(Long processoId, PapelCaso papel) {
        return repository.existsByProcessoAdministrativoIdAndPapelAndEncerradoEmIsNull(processoId, papel);
    }

    @Transactional(readOnly = true)
    public List<AlocacaoEquipeDTO.Response> listarPorProcesso(Long processoId) {
        return repository.findByProcessoAdministrativoIdOrderByCriadoEmDescIdDesc(processoId).stream()
                .map(AlocacaoEquipeMapper::toResponse)
                .toList();
    }

    /** Equipe vigente do caso, para compor a response do processo administrativo. */
    @Transactional(readOnly = true)
    public AlocacaoEquipeDTO.EquipeAtual equipeAtual(Long processoId) {
        return AlocacaoEquipeMapper.toEquipeAtual(
                repository.findByProcessoAdministrativoIdAndEncerradoEmIsNull(processoId));
    }

    /**
     * Define o responsável do papel. Se já houver um vigente, fecha-o e abre o novo
     * (troca), exigindo o motivo.
     */
    @Transactional
    public AlocacaoEquipeDTO.Response alocar(ProcessoAdministrativo processo,
                                             AlocacaoEquipeDTO.Request req) {
        AlocacaoEquipe nova = criar(processo, req);

        Optional<AlocacaoEquipe> vigente = repository
                .findByProcessoAdministrativoIdAndPapelAndEncerradoEmIsNull(processo.getId(), req.papel());

        if (vigente.isPresent()) {
            AlocacaoEquipe atual = vigente.get();

            if (atual.getPessoaResponsavel().getId().equals(nova.getPessoaResponsavel().getId())) {
                throw new ConflitoDeDadosException("Esta pessoa já é a responsável vigente neste papel");
            }
            if (req.motivoTroca() == null || req.motivoTroca().isBlank()) {
                throw new RegraDeNegocioException("Informe o motivo da troca de responsável");
            }

            LocalDateTime hoje = LocalDateTime.now(clock);
            atual.encerrar(hoje, req.motivoTroca());
            // O Hibernate executa INSERTs antes de UPDATEs no flush. Sem este flush, a nova
            // alocação seria inserida com a antiga ainda vigente e violaria o índice único.
            repository.flush();
        }

        AlocacaoEquipe salva = repository.save(nova);

//        if (vigente.isPresent() && req.reatribuirDemandasAbertas()) {
//            demandaService.reatribuirEmAberto(
//                    processo.getId(), req.papel(), salva.getPessoaResponsavel().getId());
//        }

        return AlocacaoEquipeMapper.toResponse(salva);
    }

    /** Remove o responsável sem substituí-lo. Não vale para professor em caso em andamento. */
    @Transactional
    public AlocacaoEquipeDTO.Response encerrar(Long processoId, Long alocacaoId,
                                               AlocacaoEquipeDTO.EncerramentoRequest req) {
        AlocacaoEquipe alocacao = repository.findByIdAndProcessoAdministrativoId(alocacaoId, processoId)
                .orElseThrow(() -> new EntityNotFoundException("Alocação não encontrada"));

        boolean casoEmAndamento = alocacao.getProcessoAdministrativo().getStatus()
                == StatusProcessoAdministrativo.EM_ANDAMENTO;
        if (alocacao.getPapel() == PapelCaso.PROFESSOR && casoEmAndamento) {
            throw new RegraDeNegocioException(
                    "Caso em andamento precisa de professor responsável. Troque o responsável em vez de remover.");
        }

        alocacao.encerrar(LocalDateTime.now(clock), req.motivo());
        return AlocacaoEquipeMapper.toResponse(alocacao);
    }

    // ------------------------------------------------------------------

    /** Resolve o responsável pelo papel, exigindo que esteja ativo. */
    private AlocacaoEquipe criar(ProcessoAdministrativo processo,
                                 AlocacaoEquipeDTO.Request req) {
        return switch (req.papel()) {
            case PROFESSOR -> AlocacaoEquipe.doProfessor(
                    processo, professorService.obterAtivoParaVinculo(req.responsavelId()));
            case ADVOGADO -> AlocacaoEquipe.doAdvogado(
                    processo, advogadoService.obterAtivoParaVinculo(req.responsavelId()));
        };
    }
}


