//package com.advocacia.estacio.modules.judicial.processojudicial;
//
//import jakarta.persistence.criteria.*;
//import org.springframework.data.jpa.domain.Specification;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//public class ProcessoJudicialSpecs {
//    private static final List<String> PAPEIS = List.of("advogado", "estagiario", "assistido");
//
//    public static Specification<ProcessoJudicial> envolvePessoa(Long pessoaId) {
//        return (root, query, cb) -> {
//            Predicate[] predicates = PAPEIS.stream()
//                    .map(papel -> cb.equal(root.get(papel).get("id"), pessoaId))
//                    .toArray(Predicate[]::new);
//            return cb.or(predicates);
//        };
//    }
//
//    @SuppressWarnings("unchecked")
//    public static Specification<ProcessoJudicial> comFiltros(ProcessoJudicialDTO.SearchFilter filtro) {
//        return (root, query, cb) -> {
//            boolean isCount = Long.class == query.getResultType() || long.class == query.getResultType();
//
//            Map<String, Path<Object>> pessoas = new HashMap<>();
//            if (!isCount) {
//                for(String papel : PAPEIS) {
//                    Fetch<Object, Object> f = root.fetch(papel, JoinType.LEFT);
//                    Join<Object, Object> pessoa = (Join<Object, Object>) f.fetch("pessoa", JoinType.LEFT);
//                    pessoas.put(papel, pessoa);
//                }
//            }  else if(hasTermo(filtro)) {
//                for(String papel : PAPEIS) {
//                    pessoas.put(papel, root.join(papel, JoinType.LEFT).join("pessoa", JoinType.LEFT));
//                }
//            }
//
//            List<Predicate> predicates = new ArrayList<>();
//
//            if (filtro.status() != null) {
//                predicates.add(cb.equal(root.get("status"), filtro.status()));
//            }
//            if (filtro.areaDireito() != null) {
//                predicates.add(cb.equal(root.get("areaDireito"), filtro.areaDireito()));
//            }
//            if (filtro.orgaoJulgador() != null) {
//                predicates.add(cb.equal(root.get("tribunal"), filtro.orgaoJulgador()));
//            }
//
//            if (hasTermo(filtro)) {
//                String termo = "%" + filtro.termo().trim().toLowerCase()  + "%";
//                List<Predicate> matches = PAPEIS.stream()
//                        .map(papel -> cb.like(pessoas.get(papel).get("nome"), termo))
//                        .collect(Collectors.toList());
//
//                matches.add(cb.like(cb.lower(root.get("numeroProcesso")), termo));
//                matches.add(cb.like(cb.lower(root.get("numeroProcessoPje")), termo));
//
//                predicates.add(cb.or(matches.toArray(new Predicate[0])));
//            }
//
//            query.distinct(true);
//            return cb.and(predicates.toArray(new Predicate[0]));
//        };
//    }
//    private static boolean hasTermo(ProcessoJudicialDTO.SearchFilter filtro) {
//        return filtro.termo() != null && !filtro.termo().isBlank();
//    }
//}

package com.advocacia.estacio.modules.judicial.processojudicial;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/** Mesmas convenções das outras Specs: {@code null} sem filtro, sem fetch, coluna crua. */
public final class ProcessoJudicialSpecs {

    private ProcessoJudicialSpecs() {}

    public static Specification<ProcessoJudicial> de(ProcessoJudicialDTO.Filtro f) {
        return Specification.allOf(
                doProcessoAdministrativo(f.processoAdministrativoId()),
                numeroPjeComecaCom(f.numeroPje()),
                daArea(f.areaDireitoId()),
                doOrgao(f.orgaoJulgadorId()),
                doTribunal(f.tribunalId()),
                comStatus(f.status()),
                distribuidoDesde(f.distribuidoDe()),
                distribuidoAte(f.distribuidoAte())
        );
    }

    public static Specification<ProcessoJudicial> doProcessoAdministrativo(Long id) {
        return id == null ? null
                : (root, query, cb) -> cb.equal(root.get("processoAdministrativo").get("id"), id);
    }

    /** Prefixo: aproveita o índice único de {@code numero_pje}. Sem lower(), a collation já ignora caixa. */
    public static Specification<ProcessoJudicial> numeroPjeComecaCom(String numero) {
        if (numero == null || numero.isBlank()) {
            return null;
        }
        String padrao = numero.strip().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return (root, query, cb) -> cb.like(root.get("numeroPje"), padrao, '\\');
    }

    public static Specification<ProcessoJudicial> daArea(Long id) {
        return id == null ? null : (root, query, cb) -> cb.equal(root.get("areaDireito").get("id"), id);
    }

    public static Specification<ProcessoJudicial> doOrgao(Long id) {
        return id == null ? null : (root, query, cb) -> cb.equal(root.get("orgaoJulgador").get("id"), id);
    }

    /** Único filtro com join implícito (órgão para tribunal); ambos são ManyToOne, sem duplicar linhas. */
    public static Specification<ProcessoJudicial> doTribunal(Long id) {
        return id == null ? null
                : (root, query, cb) -> cb.equal(root.get("orgaoJulgador").get("tribunal").get("id"), id);
    }

    public static Specification<ProcessoJudicial> comStatus(StatusProcessoJudicial status) {
        return status == null ? null : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<ProcessoJudicial> distribuidoDesde(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataDistribuicao"), data);
    }

    public static Specification<ProcessoJudicial> distribuidoAte(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dataDistribuicao"), data);
    }
}
