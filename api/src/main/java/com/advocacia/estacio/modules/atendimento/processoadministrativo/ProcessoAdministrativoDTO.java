package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.modules.atendimento.assistido.AssistidoDTO;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipeDTO;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ProcessoAdministrativoDTO {

    @Schema(name = "ProcessoAdministrativoRequest")
    record Request(
            @NotNull Long assistidoId,
            @NotNull Long areaDireitoId,
            @NotBlank @Size(max = 200) String titulo,
            @Size(max = 5000) String descricao
    ) {}

    @Schema(name = "ProcessoAdministrativoUpdateRequest")
    record UpdateRequest(
            @NotNull Long areaDireitoId,
            @NotBlank @Size(max = 200) String titulo,
            @Size(max = 5000) String descricao
    ) {}

    @Schema(name = "ProcessoAdministrativoEncerramentoRequest")
    record EncerramentoRequest(
            @NotNull MotivoEncerramento motivo,
            @Size(max = 1000) String observacao
    ) {}

    @Schema(name = "ProcessoAdministrativoFiltro")
    record Filtro(
            @Schema(description = "Prefixo do número do processo", example = "2026/00")
            String numero,
            String titulo,
            @Schema(description = "Status atual do processo")
            StatusProcessoAdministrativo status,
            Long assistidoId,
            String assistidoNome,
            Long areaDireitoId,
            @Schema(description = "Data inicial de criação (inclusive)", example = "2026-01-01")
            LocalDate criadoDe,
            @Schema(description = "Data final de criação (inclusive)", example = "2026-12-31")
            LocalDate criadoAte,
            @Schema(description = "Identificador do professor com alocação vigente", example = "10")
            Long professorId,
            @Schema(description = "Identificador do advogado com alocação vigente", example = "20")
            Long advogadoId,
            @Schema(description = "Filtra processos sem professor com alocação vigente", example = "false")
            Boolean semProfessor
    ) {}

    @Schema(name = "ProcessoAdministrativoResponse")
    record Response(
            Long id,
            String numero,
            String titulo,
            String descricao,
            StatusProcessoAdministrativo status,
            AssistidoDTO.Summary assistido,
            AreaDireitoDTO.Summary areaDireito,
            AlocacaoEquipeDTO.EquipeAtual equipe,
            MotivoEncerramento motivoEncerramento,
            String observacaoEncerramento,
            LocalDateTime encerradoEm,
            LocalDateTime criadoEm,
            LocalDateTime atualizadoEm,
            String criadoPor,
            String atualizadoPor
    ) {}

    @Schema(name = "ProcessoAdministrativoListResponse")
    record ListResponse(
            Long id,
            String numero,
            String titulo,
            StatusProcessoAdministrativo status,
            String assistidoNome,
            String areaDireitoNome,
            LocalDateTime criadoEm
    ) {}

    @Schema(name = "ProcessoAdministrativoSummary")
    record Summary(
            Long id,
            String numero,
            String titulo,
            String assistidoNome
    ) {}
}
