package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.atendimento.assistido.AssistidoDTO;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipeDTO;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoDTO;

public final class ProcessoAdministrativoMapper {

    private ProcessoAdministrativoMapper() {}

    /**
     * Assistido e área já chegam resolvidos e validados (ativos) pelo service.
     * O número é atribuído depois, também pelo service.
     */
    public static ProcessoAdministrativo toEntity(
            ProcessoAdministrativoDTO.Request req,
            Assistido assistido,
            AreaDireito areaDireito
    ) {
        return ProcessoAdministrativo.builder()
                .assistido(assistido)
                .areaDireito(areaDireito)
                .titulo(req.titulo().strip())
                .descricao(textoOuNulo(req.descricao()))
                .build();
    }

    public static ProcessoAdministrativoDTO.Response toResponse(
            ProcessoAdministrativo p, AlocacaoEquipeDTO.EquipeAtual equipe) {
        return new ProcessoAdministrativoDTO.Response(
                p.getId(),
                p.getNumero(),
                p.getTitulo(),
                p.getDescricao(),
                p.getStatus(),
                new AssistidoDTO.Summary(p.getAssistido()),
                new AreaDireitoDTO.Summary(p.getAreaDireito()),
                equipe,
                p.getMotivoEncerramento(),
                p.getObservacaoEncerramento(),
                p.getEncerradoEm(),
                p.getCriadoEm(),
                p.getAtualizadoEm(),
                p.getCriadoPor(),
                p.getAtualizadoPor()
        );
    }

    public static ProcessoAdministrativoDTO.ListResponse toListResponse(ProcessoAdministrativo p) {
        return new ProcessoAdministrativoDTO.ListResponse(
                p.getId(),
                p.getNumero(),
                p.getTitulo(),
                p.getStatus(),
                nomeDoAssistido(p),
                p.getAreaDireito().getNome(),
                p.getCriadoEm()
        );
    }

    public static ProcessoAdministrativoDTO.Summary toSummary(ProcessoAdministrativo p) {
        return new ProcessoAdministrativoDTO.Summary(
                p.getId(),
                p.getNumero(),
                p.getTitulo(),
                nomeDoAssistido(p)
        );
    }

    // ------------------------------------------------------------------

    private static String nomeDoAssistido(ProcessoAdministrativo p) {
        return p.getAssistido().getPessoa().getNome();
    }

    private static String textoOuNulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }
}