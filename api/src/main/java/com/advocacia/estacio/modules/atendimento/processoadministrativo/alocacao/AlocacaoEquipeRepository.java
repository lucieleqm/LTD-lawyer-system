package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlocacaoEquipeRepository extends JpaRepository<AlocacaoEquipe, Long> {

    boolean existsByProcessoAdministrativoIdAndPapelAndEncerradoEmIsNull(Long processoId, PapelCaso papel);

    @EntityGraph(attributePaths = {"professor.pessoa", "advogado.pessoa"})
    Optional<AlocacaoEquipe> findByProcessoAdministrativoIdAndPapelAndEncerradoEmIsNull(
            Long processoId, PapelCaso papel);

    @EntityGraph(attributePaths = {"professor.pessoa", "advogado.pessoa"})
    Optional<AlocacaoEquipe> findByIdAndProcessoAdministrativoId(Long id, Long processoId);

    /** Vigentes primeiro (fim nulo), depois as mais recentes. */
    @EntityGraph(attributePaths = {"professor.pessoa", "advogado.pessoa"})
    List<AlocacaoEquipe> findByProcessoAdministrativoIdOrderByIdDesc(Long processoId);
}
