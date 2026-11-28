package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

/**
 * Evento na linha do tempo de um processo judicial: algo que o tribunal fez ou algo que o
 * núcleo protocolou. Pode ter prazo e exigir providência, o que dá origem a demandas
 * (a demanda aponta para cá; esta entidade não conhece {@code Demanda}).
 *
 * <p>É um registro histórico: não estende {@code EntidadeInativavel}. Exclusão física só
 * é possível enquanto nenhuma demanda a referencia (a FK é a trava).</p>
 *
 * <p>Três datas com significados diferentes: {@code dataMovimentacao} é quando o ato aconteceu
 * no mundo real, {@code criadoEm} é quando alguém registrou no sistema e {@code prazoFinal} é
 * o limite imposto pelo tribunal.</p>
 */
@Entity
@Getter
@Table(name = "tbl_movimento", indexes = {
        @Index(name = "idx_mov_processo_data", columnList = "processo_judicial_id, data_movimentacao"),
        @Index(name = "idx_mov_prazo", columnList = "prazo_final")
})
public class Movimentacao extends EntidadeBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_judicial_id", nullable = false, updatable = false)
    private ProcessoJudicial processoJudicial;

    @Column(name = "data_movimentacao", nullable = false)
    private LocalDateTime dataMovimentacao;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private OrigemMovimentacao origem;

    // só em movimentação do tribunal
    @Column(name = "prazo_final")
    private LocalDate prazoFinal;

    @Column(name = "exige_providencia", nullable = false)
    private boolean exigeProvidencia;

    protected Movimentacao() {
    }

    @Builder
    private Movimentacao(ProcessoJudicial processoJudicial, LocalDateTime dataMovimentacao,
                         String descricao, OrigemMovimentacao origem, LocalDate prazoFinal,
                         boolean exigeProvidencia) {

        validarPrazo(dataMovimentacao, prazoFinal);
        this.processoJudicial = processoJudicial;
        this.dataMovimentacao = dataMovimentacao;
        this.descricao = descricao.strip();
        this.origem = origem;
        this.prazoFinal = prazoFinal;
        this.exigeProvidencia = exigeProvidencia;
    }

    /**
     * Ato do tribunal, com ou sem prazo e providência.
     */
    public static Movimentacao doTribunal(ProcessoJudicial processoJudicial, LocalDateTime data,
                                          String descricao, LocalDate prazoFinal,
                                          boolean exigeProvidencia) {
        return new Movimentacao(processoJudicial, data, descricao, OrigemMovimentacao.PODER_JUDICIARIO,
                prazoFinal, exigeProvidencia);
    }

    /**
     * Ato do núcleo: nunca cria prazo nem exige providência de ninguém.
     */
    public static Movimentacao doNucleo(ProcessoJudicial processoJudicial, LocalDateTime data,
                                        String descricao) {
        return new Movimentacao(processoJudicial, data, descricao, OrigemMovimentacao.NUCLEO,
                null, false);
    }

    /**
     * Corrige um registro digitado errado. Demandas já geradas guardam uma cópia do prazo
     * final, então mudar o prazo aqui não altera as demandas existentes.
     */
    public void corrigir(LocalDateTime data, String descricao, LocalDate prazoFinal,
                         boolean exigeProvidencia) {
        if (origem == OrigemMovimentacao.NUCLEO && (prazoFinal != null || exigeProvidencia)) {
            throw new RegraDeNegocioException("Movimentação do núcleo não tem prazo nem exige providência");
        }
        validarDescricao(descricao);
        validarPrazo(data, prazoFinal);
        this.dataMovimentacao = data;
        this.descricao = descricao.strip();
        this.prazoFinal = prazoFinal;
        this.exigeProvidencia = exigeProvidencia;
    }

    private static void validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new RegraDeNegocioException("A descrição da movimentação é obrigatória");
        }
    }

    private static void validarPrazo(LocalDateTime data, LocalDate prazoFinal) {
        if (prazoFinal != null && prazoFinal.isBefore(data.toLocalDate())) {
            throw new RegraDeNegocioException("O prazo final não pode ser anterior à data da movimentação");
        }
    }
}
