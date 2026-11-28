package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/**
 * Filtros de {@link Movimentacao}. Mesmas convenções das outras Specs: {@code null} quando o
 * filtro não foi informado, sem fetch (o EntityGraph cuida disso) e comparações com a coluna
 * crua, para o banco poder usar os índices.
 */
public final class MovimentacaoSpecs {

    private MovimentacaoSpecs() {
    }

    public static Specification<Movimentacao> de(MovimentacaoDTO.Filtro f) {
        return Specification.allOf(
                doProcessoJudicial(f.processoJudicialId()),
                daOrigem(f.origem()),
                dataDesde(f.dataDe()),
                dataAte(f.dataAte()),
                prazoDesde(f.prazoDe()),
                prazoAte(f.prazoAte()),
                exigeProvidencia(f.exigeProvidencia())
        );
    }

    public static Specification<Movimentacao> doProcessoJudicial(Long id) {
        return id == null ? null
                : (root, query, cb) -> cb.equal(root.get("processoJudicial").get("id"), id);
    }

    public static Specification<Movimentacao> daOrigem(OrigemMovimentacao origem) {
        return origem == null ? null : (root, query, cb) -> cb.equal(root.get("origem"), origem);
    }

    /**
     * {@code dataMovimentacao >= início do dia}.
     */
    public static Specification<Movimentacao> dataDesde(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataMovimentacao"), data.atStartOfDay());
    }

    /**
     * {@code dataMovimentacao < início do dia seguinte}: inclui o dia inteiro sem usar {@code date()}.
     */
    public static Specification<Movimentacao> dataAte(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.lessThan(root.get("dataMovimentacao"), data.plusDays(1).atStartOfDay());
    }

    public static Specification<Movimentacao> prazoDesde(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("prazoFinal"), data);
    }

    public static Specification<Movimentacao> prazoAte(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("prazoFinal"), data);
    }

    public static Specification<Movimentacao> exigeProvidencia(Boolean valor) {
        return valor == null ? null
                : (root, query, cb) -> cb.equal(root.get("exigeProvidencia"), valor);
    }
}