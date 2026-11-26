package com.advocacia.estacio.modules.judicial.processojudicial;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProcessoJudicialRepository extends JpaRepository<ProcessoJudicial, Long>, JpaSpecificationExecutor<ProcessoJudicial> {

    @EntityGraph(attributePaths = {
            "advogado.pessoa",
            "estagiario.pessoa",
            "assistido.pessoa",
            "partesEnvolvidas"
    })
    @Query("SELECT p FROM ProcessoJudicial p WHERE p.id = :id")
    Optional<ProcessoJudicial> buscarDetalhesPorId(@Param("id") Long id);

    @Query(value = "SELECT NEXT VALUE FOR seq_numero_processo", nativeQuery = true)
    Long obterProximoSequencial();

    boolean existsByNumeroPje(String numeroPje);
}
