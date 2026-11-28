package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import com.advocacia.estacio.modules.identidade.usuario.UsuarioRole;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicialService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovimentacaoService {

    private static final Set<UsuarioRole> PODEM_REGISTRAR = EnumSet.of(
            UsuarioRole.ESTAGIARIO, UsuarioRole.PROFESSOR, UsuarioRole.ADVOGADO, UsuarioRole.ADMIN);

    private final MovimentacaoRepository repository;
    private final ProcessoJudicialService processoJudicialService;


    // ------------------------------------------------------------------
    // Registro
    // ------------------------------------------------------------------

    /**
     * Transcrição, feita por uma pessoa, de um ato do tribunal visto no PJe ou em outro sistema.
     */
    @Transactional
    public MovimentacaoDTO.Response registrar(Long processoJudicialId, Usuario executor,
                                              MovimentacaoDTO.Request req) {
        exigirPapel(PODEM_REGISTRAR, executor, "registrar movimentações");
        ProcessoJudicial processo = processoJudicialService.obterEntidade(processoJudicialId);

        Movimentacao movimentacao = Movimentacao.doTribunal(
                processo, req.dataMovimentacao(), req.descricao(), req.prazoFinal(),
                req.exigeProvidencia());

        return MovimentacaoMapper.toResponse(repository.save(movimentacao));
    }

    /**
     * Usado pelo {@code DemandaService} ao protocolar. É a declaração do advogado de que a
     * petição foi protocolada, com a data informada por ele; o sistema não verifica no tribunal.
     * A data (não futura, não anterior à demanda) é validada por quem chama.
     */
    @Transactional
    public Movimentacao registrarDoNucleo(ProcessoJudicial processo, String descricao, LocalDateTime data) {
        return repository.save(Movimentacao.doNucleo(processo, data, descricao));
    }

    // ------------------------------------------------------------------
    // Consulta
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<MovimentacaoDTO.ListResponse> listar(MovimentacaoDTO.Filtro filtro, Pageable pageable) {
        return repository.findAll(MovimentacaoSpecs.de(filtro), pageable)
                .map(MovimentacaoMapper::toListResponse);
    }

    /**
     * Linha do tempo de um processo: o processo vem do caminho, não do filtro.
     */
    @Transactional(readOnly = true)
    public Page<MovimentacaoDTO.ListResponse> listarDoProcesso(Long processoJudicialId,
                                                               MovimentacaoDTO.Filtro filtro,
                                                               Pageable pageable) {
        processoJudicialService.obterEntidade(processoJudicialId); // 404 se não existe
        Specification<Movimentacao> spec = Specification.allOf(
                MovimentacaoSpecs.doProcessoJudicial(processoJudicialId),
                MovimentacaoSpecs.de(filtro));
        return repository.findAll(spec, pageable).map(MovimentacaoMapper::toListResponse);
    }

    /**
     * Para quem precisa da entidade (ex.: demanda originada por uma movimentação).
     */
    @Transactional(readOnly = true)
    public Movimentacao obterEntidade(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public MovimentacaoDTO.Response buscarPorId(Long id) {
        return MovimentacaoMapper.toResponse(buscarEntidade(id));
    }


    // --------- CORREÇÃO E EXCLUSÃO ----------

    @Transactional
    public MovimentacaoDTO.Response corrigir(Long id, Usuario executor, MovimentacaoDTO.Request req) {
        Movimentacao movimentacao = buscarEntidade(id);
        exigirAutorOuAdmin(movimentacao, executor);

        movimentacao.corrigir(req.dataMovimentacao(), req.descricao(), req.prazoFinal(), req.exigeProvidencia());
        return MovimentacaoMapper.toResponse(movimentacao);
    }

    /**
     * Exclusão física, só para erro de lançamento: bloqueada se uma demanda
     * a referencia (a FK do banco é a trava; ex.: a movimentação do protocolo).
     */
    @Transactional
    public void excluir(Long id, Usuario executor) {
        Movimentacao movimentacao = buscarEntidade(id);
        exigirAutorOuAdmin(movimentacao, executor);

        try {
            repository.delete(movimentacao);
            repository.flush(); // força o DELETE agora, para a violação de FK ocorrer aqui
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException(
                    "Esta movimentação está vinculada a uma demanda e não pode ser excluída");
        }
    }

    // ------- AUXILIARES PRIVADOS ------------

    private Movimentacao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movimentação não encontrada"));
    }

    private void exigirPapel(Set<UsuarioRole> permitidos, Usuario usuario, String acao) {
        if (!permitidos.contains(usuario.getRole())) {
            throw new AccessDeniedException("Seu perfil não pode " + acao);
        }
    }

    /**
     * Corrigir e excluir: quem lançou ou o admin.
     */
    private void exigirAutorOuAdmin(Movimentacao movimentacao, Usuario usuario) {
        boolean admin = usuario.getRole() == UsuarioRole.ADMIN;
        boolean autor = usuario.getLogin().equals(movimentacao.getCriadoPor());
        if (!admin && !autor) {
            throw new AccessDeniedException("Apenas quem registrou a movimentação pode alterá-la");
        }
    }
}
