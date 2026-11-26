package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProcessoAdministrativoRepository extends JpaRepository<ProcessoAdministrativo, Long>,
        JpaSpecificationExecutor<ProcessoAdministrativo> {

    @Override
    @EntityGraph(attributePaths = {"assistido.pessoa", "areaDireito"})
    Page<ProcessoAdministrativo> findAll(Specification<ProcessoAdministrativo> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"assistido.pessoa", "areaDireito"})
    Optional<ProcessoAdministrativo> findById(Long id);

    /**
     * Opções para select: número por prefixo (usa o índice), título ou nome do assistido
     * por "contém". A collation padrão do MariaDB já ignora maiúsculas/minúsculas.
     */
    @EntityGraph(attributePaths = {"assistido.pessoa", "areaDireito"})
    @Query("""
           select p from ProcessoAdministrativo p
           where p.numero like concat(:termo, '%')
              or p.titulo like concat('%', :termo, '%')
              or p.assistido.pessoa.nome like concat('%', :termo, '%')
           """)
    Slice<ProcessoAdministrativo> buscarOpcoes(@Param("termo") String termo, Pageable pageable);

    /** Útil para barrar a exclusão física de um assistido que já tem caso. */
    boolean existsByAssistidoId(Long assistidoId);

    @Query(value = "select nextval(seq_processo_administrativo)", nativeQuery = true)
    Long obterProximoSequencial();
}
