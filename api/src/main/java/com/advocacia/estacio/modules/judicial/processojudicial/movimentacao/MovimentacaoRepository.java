package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MovimentacaoRepository
        extends JpaRepository<Movimentacao, Long>, JpaSpecificationExecutor<Movimentacao> {

    // Listagem: o ListResponse mostra o número do processo judicial
    @Override
    @EntityGraph(attributePaths = {"processoJudicial"})
    Page<Movimentacao> findAll(Specification<Movimentacao> spec, Pageable pageable);

    // Detalhe: também mostra quem conferiu
    @Override
    @EntityGraph(attributePaths = {"processoJudicial", "conferidaPor.pessoa"})
    Optional<Movimentacao> findById(Long id);

    /** Útil para barrar a exclusão física de um processo judicial que já tem histórico. */
    boolean existsByProcessoJudicialId(Long processoJudicialId);
}
