package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativoDTO;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoDTO;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgadorDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ProcessoJudicialDTO {
    @Schema(name = "ParteEnvolvidaRequest")
    record ParteRequest(
            @NotBlank(message = "O nome da parte é obrigatório")
            @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres")
            String nome,

            @NotNull(message = "Informe o papel da parte")
            PapelNoProcesso papel,

            @Size(max = 50, message = "A especificação deve ter no máximo 50 caracteres")
            String especificacaoPapel
    ) {
    }

    @Schema(name = "ParteEnvolvidaResponse")
    record ParteResponse(Long id, String nome, PapelNoProcesso papel, String especificacaoPapel) {
    }

    @Schema(name = "ProcessoJudicialCreateRequest")
    record CreateRequest(
            @NotNull(message = "Selecione o processo administrativo")
            Long processoAdministrativoId,

            @Schema(description = "Número do processo no PJe", example = "0001234-56.2026.8.10.0001")
            @NotBlank(message = "O número do PJe é obrigatório")
            @Pattern(regexp = "^\\d{7}-\\d{2}\\.\\d{4}\\.\\d\\.\\d{2}\\.\\d{4}$",
                    message = "Use o formato 0000000-00.0000.0.00.0000")
            String numeroPje,

            @NotNull(message = "Selecione a área do direito") Long areaDireitoId,
            @NotNull(message = "Selecione o órgão julgador") Long orgaoJulgadorId,

            @PastOrPresent(message = "A data de distribuição não pode estar no futuro")
            LocalDate dataDistribuicao,

            @Size(max = 255, message = "O assunto deve ter no máximo 255 caracteres")
            String assunto,

            @Valid List<ParteRequest> partes
    ) {
    }

    /**
     * O processo administrativo não muda depois de criado, por isso não está aqui.
     */
    @Schema(name = "ProcessoJudicialUpdateRequest")
    record UpdateRequest(
            @Pattern(regexp = "^\\d{7}-\\d{2}\\.\\d{4}\\.\\d\\.\\d{2}\\.\\d{4}$",
                    message = "Use o formato 0000000-00.0000.0.00.0000")
            @NotBlank(message = "O número do PJe é obrigatório")
            String numeroPje,

            @NotNull(message = "Selecione a área do direito") Long areaDireitoId,
            @NotNull(message = "Selecione o órgão julgador") Long orgaoJulgadorId,

            @PastOrPresent(message = "A data de distribuição não pode estar no futuro")
            LocalDate dataDistribuicao,

            @Size(max = 255, message = "O assunto deve ter no máximo 255 caracteres")
            String assunto,

            @Schema(description = "Substitui todas as partes. Omitido: mantém as atuais")
            @Valid List<ParteRequest> partes
    ) {
    }

    @Schema(name = "ProcessoJudicialStatusRequest")
    record StatusRequest(@NotNull(message = "Informe a situação") StatusProcessoJudicial status) {
    }

    @Schema(name = "ProcessoSearchFilter")
    record SearchFilter(
            String termo,
            AreaDireito areaDireito,
            OrgaoJulgador orgaoJulgador,
            StatusProcessoJudicial status
    ) {
    }

    @Schema(name = "ProcessoJudicialFiltro")
    record Filtro(
            Long processoAdministrativoId,
            @Schema(description = "Busca por prefixo do número") String numeroPje,
            Long areaDireitoId,
            Long orgaoJulgadorId,
            Long tribunalId,
            StatusProcessoJudicial status,
            @Schema(description = "Distribuição a partir de") LocalDate distribuidoDe,
            @Schema(description = "Distribuição até") LocalDate distribuidoAte
    ) {
    }

    @Schema(name = "ProcessoJudicialResponse")
    record Response(
            Long id,
            String numeroPje,
            ProcessoAdministrativoDTO.Summary processoAdministrativo,
            AreaDireitoDTO.Summary areaDireito,
            OrgaoJulgadorDTO.Summary orgaoJulgador,
            LocalDate dataDistribuicao,
            String assunto,
            StatusProcessoJudicial status,
            List<ParteResponse> partes,
            LocalDateTime criadoEm,
            LocalDateTime atualizadoEm,
            String criadoPor,
            String atualizadoPor
    ) {
    }

    @Schema(name = "ProcessoJudicialListResponse")
    record ListResponse(
            Long id,
            String numeroPje,
            String assunto,
            StatusProcessoJudicial status,
            String orgaoJulgadorNome,
            String areaDireitoNome,
            LocalDate dataDistribuicao
    ) {
    }

    @Schema(name = "ProcessoJudicialSummary")
    record Summary(Long id, String numeroPje, String orgaoJulgadorNome) {
    }
}
