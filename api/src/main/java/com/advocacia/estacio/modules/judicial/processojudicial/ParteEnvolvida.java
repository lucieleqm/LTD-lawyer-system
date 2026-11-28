package com.advocacia.estacio.modules.judicial.processojudicial;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Parte de um processo judicial (autor, réu etc.). Só existe dentro do processo: é criada,
 * substituída e removida por ele (cascade + orphanRemoval), por isso tem o próprio id e não
 * estende {@code EntidadeBase}, e o vínculo é definido só pelo {@link ProcessoJudicial}.
 */
@Entity
@Table(name = "tbl_parte_envolvida")
@Getter
public class ParteEnvolvida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_judicial_id", nullable = false)
    private ProcessoJudicial processoJudicial;

    @Column(nullable = false, length = 255)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private PapelNoProcesso papel;

    // preenchido caso papel seja 'OUTROS'
    @Column(name = "especificacao_papel", length = 50)
    private String especificacaoPapel;

    protected ParteEnvolvida() {
    }

    @Builder
    public ParteEnvolvida(String nome, PapelNoProcesso papel, String especificacaoPapel) {
        this.nome = nome;
        this.papel = papel;
        this.especificacaoPapel = especificacaoPapel;
    }

    // visível só no pacote: quem vincula é o ProcessoJudicial
    void vincular(ProcessoJudicial processoJudicial) {
        this.processoJudicial = processoJudicial;
    }
}