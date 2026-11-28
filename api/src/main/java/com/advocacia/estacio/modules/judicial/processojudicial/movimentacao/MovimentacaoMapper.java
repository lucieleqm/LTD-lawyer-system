package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

public class MovimentacaoMapper {
    private MovimentacaoMapper() {
    }

    public static MovimentacaoDTO.Response toResponse(Movimentacao m) {
        return new MovimentacaoDTO.Response(
                m.getId(),
                m.getProcessoJudicial().getId(),
                m.getProcessoJudicial().getNumeroPje(),
                m.getDataMovimentacao(),
                m.getDescricao(),
                m.getOrigem(),
                m.getPrazoFinal(),
                m.isExigeProvidencia(),
                m.getCriadoEm(),
                m.getAtualizadoEm(),
                m.getCriadoPor(),
                m.getAtualizadoPor()
        );
    }

    public static MovimentacaoDTO.ListResponse toListResponse(Movimentacao m) {
        return new MovimentacaoDTO.ListResponse(
                m.getId(),
                m.getProcessoJudicial().getNumeroPje(),
                m.getDataMovimentacao(),
                m.getDescricao(),
                m.getOrigem(),
                m.getPrazoFinal(),
                m.isExigeProvidencia()
        );
    }

    public static MovimentacaoDTO.Summary toSummary(Movimentacao m) {
        return new MovimentacaoDTO.Summary(
                m.getId(), m.getDataMovimentacao(), m.getDescricao(), m.getOrigem());
    }


}
