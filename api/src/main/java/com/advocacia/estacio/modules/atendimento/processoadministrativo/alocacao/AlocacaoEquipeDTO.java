package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface AlocacaoEquipeDTO {

    @Schema(name = "AlocacaoEquipeRequest")
    record Request(
            @NotNull(message = "Informe o papel")
            PapelCaso papel,

            @Schema(description = "Id do professor ou do advogado, conforme o papel")
            @NotNull(message = "Selecione o responsável")
            Long responsavelId,

            @Schema(description = "Obrigatório quando já existe um responsável vigente para o papel")
            @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres")
            String motivoTroca,

            @Schema(description = "Ao trocar, transfere as demandas em aberto para o novo responsável")
            boolean reatribuirDemandasAbertas
    ) {}

    @Schema(name = "AlocacaoEquipeEncerramentoRequest")
    record EncerramentoRequest(
            @NotBlank(message = "Informe o motivo")
            @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres")
            String motivo
    ) {}

    @Schema(name = "AlocacaoEquipeResponsavel")
    record Responsavel(Long id, String nome) {}

    @Schema(name = "AlocacaoEquipeResponse")
    record Response(
            Long id,
            PapelCaso papel,
            Responsavel responsavel,
            boolean vigente,
            String motivoTroca,
            LocalDateTime encerradoEm,
            LocalDateTime criadoEm,
            String criadoPor
    ) {}

    /** Responsável vigente de um papel, com o início da alocação. */
    @Schema(name = "AlocacaoEquipeResponsavelAlocado")
    record ResponsavelAlocado(Long id, String nome, LocalDateTime desde) {}

    /** Equipe vigente do caso. Cada papel pode estar vazio: o caso nasce sem equipe. */
    @Schema(name = "AlocacaoEquipeEquipeAtual")
    record EquipeAtual(ResponsavelAlocado professor, ResponsavelAlocado advogado) {
        public static EquipeAtual vazia() {
            return new EquipeAtual(null, null);
        }
    }
}
