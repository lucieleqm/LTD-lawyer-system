package com.advocacia.estacio.modules.demanda;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.modules.judicial.processojudicial.movimentacao.Movimentacao;
import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.demanda.tramitacoes.DemandaTramitacao;
import com.advocacia.estacio.modules.membros.estagiario.Estagiario;
import com.advocacia.estacio.modules.membros.professor.Professor;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tbl_demanda")
@Getter
public class Demanda extends EntidadeBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_administrativo_id", nullable = false, updatable = false)
    private ProcessoAdministrativo processoAdministrativo;

    // nulo até o protocolo (petição inicial) ou desde a criação (processo já existente)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processo_judicial_id")
    private ProcessoJudicial processoJudicial;

    // causa: movimentação do tribunal que gerou esta demanda
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimentacao_origem_id", updatable = false)
    private Movimentacao movimentacaoOrigem;

    // consequência: movimentação do núcleo registrada ao protocolar
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movimentacao_protocolo_id")
    private Movimentacao movimentacaoProtocolo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, updatable = false)
    private OrigemDemanda origem;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(name = "descricao", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "etapa_atual")
    private EtapaDemanda etapaAtual = EtapaDemanda.ELABORACAO;

    @Column(name = "prazo_final", nullable = false)
    private LocalDate prazoFinal;

    @Column(name = "prazo_documentos")
    private LocalDate prazoDocumentos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advogado_id")
    private Advogado advogado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estagiario_id")
    private Estagiario estagiario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id")
    private Professor professor;

    @Column(name = "protocolada_em")
    private LocalDateTime protocoladaEm;

    @OneToMany(mappedBy = "demanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DemandaTramitacao> tramitacoes = new ArrayList<>();

    protected Demanda() {
    }

    public void atualizarDados(Advogado advogado, Estagiario estagiario, Professor professor,
                               String descricao, LocalDate prazoDocumentos, Integer diasAdicionais,
                               EtapaDemanda etapaAtual) {

        this.advogado = advogado;
        this.estagiario = estagiario;
        this.professor = professor;
        this.descricao = descricao;
        this.prazoDocumentos = prazoDocumentos;

        if (this.prazoDocumentos != null && diasAdicionais != null) {
            this.prazoFinal = this.prazoDocumentos.plusDays(diasAdicionais);
        }

        this.etapaAtual = etapaAtual;

    }

    // TODO: hashCode() e equals()

    @Builder
    public Demanda(ProcessoAdministrativo processoAdministrativo, ProcessoJudicial processoJudicial,
                   Movimentacao movimentacaoOrigem, OrigemDemanda origem,
                   String titulo, String descricao, LocalDate prazoFinal, EtapaDemanda etapaAtual,
                   LocalDate prazoDocumentos, Estagiario estagiario, Professor professor,
                   Advogado advogado) {

        this.processoAdministrativo = processoAdministrativo;
        this.processoJudicial = processoJudicial;
        this.movimentacaoOrigem = movimentacaoOrigem;
        this.origem = origem;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prazoFinal = prazoFinal;
        this.prazoDocumentos = prazoDocumentos;
        this.etapaAtual = etapaAtual;
        this.estagiario = estagiario;
        this.professor = professor;
        this.advogado = advogado;
    }

    // ===============================================
    // MÉTODOS AUXILIARES
    // ===============================================

    /**
     * Adiciona uma tramitação à Demanda e sincroniza o estado de ambos.
     */
    public void adicionarTramitacao(DemandaTramitacao tramitacao) {
        this.tramitacoes.add(tramitacao);
        tramitacao.setDemanda(this);
        if (tramitacao.getTipoTramitacao().getEtapaDestino() != null) {
            this.etapaAtual = tramitacao.getTipoTramitacao().getEtapaDestino();
        }
    }

    @Transient
    public Tempestividade getTempestividade() {
        return LocalDate.now(ZoneId.of("America/Fortaleza")).isAfter(prazoFinal)
                ? Tempestividade.FORA_DO_PRAZO
                : Tempestividade.DENTRO_DO_PRAZO;
    }

}
