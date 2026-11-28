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

    /** Mais recentes primeiro; a vigente é sempre a mais recente do seu papel. */
    @EntityGraph(attributePaths = {"professor.pessoa", "advogado.pessoa"})
    List<AlocacaoEquipe> findByProcessoAdministrativoIdOrderByCriadoEmDescIdDesc(Long processoId);

    /** Equipe vigente do caso em uma só query (professor e advogado). */
    @EntityGraph(attributePaths = {"professor.pessoa", "advogado.pessoa"})
    List<AlocacaoEquipe> findByProcessoAdministrativoIdAndEncerradoEmIsNull(Long processoId);
}
