package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;

import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;

import java.util.List;

public final class AlocacaoEquipeMapper {

    private AlocacaoEquipeMapper() {}

    public static AlocacaoEquipeDTO.Response toResponse(AlocacaoEquipe a) {
        Pessoa pessoa = a.getPessoaResponsavel();
        return new AlocacaoEquipeDTO.Response(
                a.getId(),
                a.getPapel(),
                new AlocacaoEquipeDTO.Responsavel(pessoa.getId(), pessoa.getNome()),
                a.isVigente(),
                a.getMotivoTroca(),
                a.getEncerradoEm(),
                a.getCriadoEm(),
                a.getCriadoPor()
        );
    }

    /** Monta a equipe a partir das alocações vigentes (no máximo uma por papel). */
    public static AlocacaoEquipeDTO.EquipeAtual toEquipeAtual(List<AlocacaoEquipe> vigentes) {
        return new AlocacaoEquipeDTO.EquipeAtual(
                vigenteDo(vigentes, PapelCaso.PROFESSOR),
                vigenteDo(vigentes, PapelCaso.ADVOGADO));
    }

    private static AlocacaoEquipeDTO.ResponsavelAlocado vigenteDo(List<AlocacaoEquipe> vigentes, PapelCaso papel) {
        return vigentes.stream()
                .filter(a -> a.getPapel() == papel)
                .findFirst()
                .map(a -> {
                    Pessoa pessoa = a.getPessoaResponsavel();
                    return new AlocacaoEquipeDTO.ResponsavelAlocado(pessoa.getId(), pessoa.getNome(), a.getCriadoEm());
                })
                .orElse(null);
    }
}
