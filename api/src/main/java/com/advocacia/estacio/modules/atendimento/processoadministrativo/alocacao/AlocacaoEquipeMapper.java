package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;

import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;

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
}
