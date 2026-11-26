package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface MovimentacaoDTO {

    /**
     * Registro e correção de uma movimentação do tribunal. O processo vem da rota
     * ({@code /processos-judiciais/{id}/movimentacoes}); a origem (tribunal) e a forma de
     * registro (manual) são definidas pelo service, não pelo cliente.
     *
     * <p>Regras entre campos (prazo não anterior à data, ato do núcleo sem prazo) ficam na
     * entidade; data no futuro e permissões, no service.</p>
     */
    @Schema(name = "MovimentacaoRequest")
    record Request(
            @Schema(description = "Quando o ato ocorreu no tribunal, como aparece no PJe")
            @NotNull(message = "Informe a data da movimentação")
            @PastOrPresent(message = "A data da movimentação não pode estar no futuro")
            LocalDateTime dataMovimentacao,

            @NotBlank(message = "A descrição é obrigatória")
            @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
            String descricao,

            // sem @FutureOrPresent de propósito: o lançamento pode ser feito depois do vencimento
            @Schema(description = "Prazo fixado pelo tribunal, quando houver")
            LocalDate prazoFinal,

            @Schema(description = "O núcleo precisa tomar alguma providência (com ou sem prazo)")
            boolean exigeProvidencia
    ) {}

    @Schema(name = "MovimentacaoFiltro")
    record Filtro(
            @Schema(description = "Usado na listagem geral; na rota do processo vem do caminho")
            Long processoJudicialId,
            OrigemMovimentacao origem,
            @Schema(description = "Data da movimentação a partir de") LocalDate dataDe,
            @Schema(description = "Data da movimentação até") LocalDate dataAte,
            @Schema(description = "Prazo final a partir de") LocalDate prazoDe,
            @Schema(description = "Prazo final até") LocalDate prazoAte,
            Boolean exigeProvidencia,
            @Schema(description = "true: somente com prazo ou providência ainda não conferidos")
            Boolean pendenteDeConferencia
    ) {}

    @Schema(name = "MovimentacaoResponse")
    record Response(
            Long id,
            Long processoJudicialId,
            String numeroProcessoJudicial,
            LocalDateTime dataMovimentacao,
            String descricao,
            OrigemMovimentacao origem,
            LocalDate prazoFinal,
            boolean exigeProvidencia,
            LocalDateTime criadoEm,
            LocalDateTime atualizadoEm,
            String criadoPor,
            String atualizadoPor
    ) {}

    /** Linha do tempo do processo e painel de prazos. */
    @Schema(name = "MovimentacaoListResponse")
    record ListResponse(
            Long id,
            String numeroProcessoJudicial,
            LocalDateTime dataMovimentacao,
            String descricao,
            OrigemMovimentacao origem,
            LocalDate prazoFinal,
            boolean exigeProvidencia,
            boolean pendenteDeConferencia
    ) {}

    /** Resumo para aninhar em outros DTOs (ex.: a movimentação que originou uma demanda). */
    @Schema(name = "MovimentacaoSummary")
    record Summary(
            Long id,
            LocalDateTime dataMovimentacao,
            String descricao,
            OrigemMovimentacao origem
    ) {}
}
