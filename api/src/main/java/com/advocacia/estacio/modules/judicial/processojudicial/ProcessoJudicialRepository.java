package com.advocacia.estacio.modules.judicial.processojudicial;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProcessoJudicialRepository extends JpaRepository<ProcessoJudicial, Long>, JpaSpecificationExecutor<ProcessoJudicial> {

    @Override
    @EntityGraph(attributePaths = {"orgaoJulgador", "areaDireito"})
    Page<ProcessoJudicial> findAll(Specification<ProcessoJudicial> spec, Pageable pageable);

    // Detalhe: tudo que o Response mostra, incluindo as partes (coleção, mas é um único registro)
    @Override
    @EntityGraph(attributePaths = {
            "processoAdministrativo.assistido.pessoa", "areaDireito",
            "orgaoJulgador.tribunal", "partesEnvolvidas"})
    Optional<ProcessoJudicial> findById(Long id);

    boolean existsByNumeroPje(String numeroPje);

    boolean existsByNumeroPjeAndIdNot(String numeroPje, Long id);
}
