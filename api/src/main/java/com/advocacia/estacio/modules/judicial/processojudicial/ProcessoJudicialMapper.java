package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativoMapper;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoDTO;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgadorDTO;

import java.util.List;

public class ProcessoJudicialMapper {

    private ProcessoJudicialMapper() {}

    public static ProcessoJudicialDTO.Response toResponse(ProcessoJudicial p) {
        return new ProcessoJudicialDTO.Response(
                p.getId(),
                p.getNumeroPje(),
                ProcessoAdministrativoMapper.toSummary(p.getProcessoAdministrativo()),
                new AreaDireitoDTO.Summary(p.getAreaDireito()),
                new OrgaoJulgadorDTO.Summary(p.getOrgaoJulgador()),
                p.getDataDistribuicao(),
                p.getAssunto(),
                p.getStatus(),
                p.getPartesEnvolvidas().stream().map(ProcessoJudicialMapper::toParteResponse).toList(),
                p.getCriadoEm(),
                p.getAtualizadoEm(),
                p.getCriadoPor(),
                p.getAtualizadoPor()
        );
    }

    public static ProcessoJudicialDTO.ListResponse toListResponse(ProcessoJudicial p) {
        return new ProcessoJudicialDTO.ListResponse(
                p.getId(),
                p.getNumeroPje(),
                p.getAssunto(),
                p.getStatus(),
                p.getOrgaoJulgador().getNome(),
                p.getAreaDireito().getNome(),
                p.getDataDistribuicao()
        );
    }

    public static ProcessoJudicialDTO.Summary toSummary(ProcessoJudicial p) {
        return new ProcessoJudicialDTO.Summary(p.getId(), p.getNumeroPje(), p.getOrgaoJulgador().getNome());
    }

    public static List<ParteEnvolvida> toPartes(List<ProcessoJudicialDTO.ParteRequest> partes) {
        if (partes == null) {
            return List.of();
        }
        return partes.stream()
                .map(r -> new ParteEnvolvida(r.nome().strip(), r.papel(), textoOuNulo(r.especificacaoPapel())))
                .toList();
    }

    private static ProcessoJudicialDTO.ParteResponse toParteResponse(ParteEnvolvida parte) {
        return new ProcessoJudicialDTO.ParteResponse(
                parte.getId(), parte.getNome(), parte.getPapel(), parte.getEspecificacaoPapel());
    }

    private static String textoOuNulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.strip();
    }
}
