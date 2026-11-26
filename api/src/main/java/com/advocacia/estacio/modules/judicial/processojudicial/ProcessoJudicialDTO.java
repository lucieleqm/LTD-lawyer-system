package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public interface ProcessoJudicialDTO {
    @Schema(name = "ParteEnvolvidaRequest")
    record ParteEnvolvidaRequest(
            @NotBlank String nome,
            @NotNull PapelNoProcesso papel,
            String especificacaoPapel
    ) {
        public ParteEnvolvida toEntity() {
            return ParteEnvolvida.builder()
                    .nome(this.nome)
                    .papel(this.papel)
                    .especificacaoPapel(this.especificacaoPapel)
                    .build();
        }
    }

    @Schema(name = "ProcessoCreateRequest")
    record CreateRequest(
            String numeroPje,
            @NotNull Long areaDireitoId,
            @NotNull Long orgaoJulgadorId,
            LocalDate dataDistribuicao,
            String assunto,
            List<ParteEnvolvidaRequest> partesEnvolvidas
    ) {
        public ProcessoJudicial toEntity(AreaDireito areaDireito, OrgaoJulgador orgaoJulgador) {
            ProcessoJudicial processoJudicial = ProcessoJudicial.builder()
                    .numeroPje(numeroPje)
                    .dataDistribuicao(dataDistribuicao)
                    .status(StatusProcessoJudicial.TRAMITANDO)
                    .areaDireito(areaDireito)
                    .orgaoJulgador(orgaoJulgador)
                    .assunto(assunto)
                    .build();

            if(this.partesEnvolvidas != null) {
                this.partesEnvolvidas.forEach(reqParte -> {
                    processoJudicial.adicionarParteEnvolvida(reqParte.toEntity());
                });
            }
            return processoJudicial;
        }
    }

    @Schema(name = "ParteEnvolvidaResponse")
    public record ParteEnvolvidaResponse(
            Long id,
            String nome,
            String papel,
            String especificacaoPapel
    ) {
        public ParteEnvolvidaResponse(ParteEnvolvida entidade) {
            this(
                    entidade.getId(),
                    entidade.getNome(),
                    entidade.getPapel().name(),
                    entidade.getEspecificacaoPapel()
            );
        }
    }

    @Schema(name = "ProcessoResponse")
    record Response(
            Long id,
            String numeroPje,
            AreaDireito areaDireito,
            OrgaoJulgador orgaoJulgador,
            String assunto,
            StatusProcessoJudicial status,
            LocalDate dataDistribuicao,
            List<ParteEnvolvidaResponse> partesEnvolvidas,
            LocalDateTime atualizadoEm,
            LocalDateTime criadoEm

    ){
        public Response(ProcessoJudicial processoJudicial) {
            this(
                    processoJudicial.getId(),
                    processoJudicial.getNumeroPje(),
                    processoJudicial.getAreaDireito(),
                    processoJudicial.getOrgaoJulgador(),
                    processoJudicial.getAssunto(),
                    processoJudicial.getStatus(),
                    processoJudicial.getDataDistribuicao(),
                    processoJudicial.getPartesEnvolvidas() != null
                            ? processoJudicial.getPartesEnvolvidas().stream()
                            .map(ParteEnvolvidaResponse::new)
                            .toList()
                            : new ArrayList<>(),
                    processoJudicial.getAtualizadoEm(),
                    processoJudicial.getCriadoEm()
            );
        }
    }

    @Schema(name = "ProcessoSearchFilter")
    record SearchFilter(
            String termo,
            AreaDireito areaDireito,
            OrgaoJulgador orgaoJulgador,
            StatusProcessoJudicial status
    ) {}

    @Schema(name = "ProcessoListResponse")
    record ListResponse(
            Long id,
            String numeroPje,
            OrgaoJulgador orgaoJulgador,
            AreaDireito areaDireito,
            StatusProcessoJudicial status,
            LocalDate dataDistribuicao
    ) {
        public ListResponse(ProcessoJudicial processoJudicial) {
            this(
                    processoJudicial.getId(),
                    processoJudicial.getNumeroPje(),
                    processoJudicial.getOrgaoJulgador (),
                    processoJudicial.getAreaDireito(),
                    processoJudicial.getStatus(),
                    processoJudicial.getDataDistribuicao()
            );
        }
    }

    @Schema(name = "ProcessoUpdateRequest")
    record UpdateRequest(
            @NotNull Long advogadoId,
            @NotNull Long estagiarioId,
            @NotNull Long assistidoId,
            String numeroProcessoPje,
            AreaDireito areaDireito,
            String assunto,
            OrgaoJulgador orgaoJulgador,
            StatusProcessoJudicial status,
            LocalDate prazoFinal,
            @Valid List<ParteEnvolvidaRequest> partesEnvolvidas
    ) {}
}
