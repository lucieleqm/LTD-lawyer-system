package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "tbl_processo_administrativo", indexes = {
        @Index(name = "idx_proc_adm_assistido", columnList = "assistido_id"),
        @Index(name = "idx_proc_adm_area", columnList = "area_direito_id"),
        @Index(name = "idx_proc_adm_status", columnList = "status"),
        @Index(name = "idx_proc_adm_criado_em", columnList = "criado_em")
})
public class ProcessoAdministrativo extends EntidadeBase {

    @Column(nullable = false, unique = true, updatable = false, length = 20)
    private String numero;      // ano/sequencial, gerado pelo sistema

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assistido_id", nullable = false, updatable = false)
    private Assistido assistido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_direito_id", nullable = false)
    private AreaDireito areaDireito;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "text")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusProcessoAdministrativo status = StatusProcessoAdministrativo.ABERTO;

    @Column(name = "encerrado_em")
    private LocalDateTime encerradoEm;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_encerramento", length = 30)
    private MotivoEncerramento motivoEncerramento;

    @Column(name = "observacao_encerramento", length = 1000)
    private String observacaoEncerramento;

    protected ProcessoAdministrativo() {
    }

    @Builder
    public ProcessoAdministrativo(Assistido assistido, AreaDireito areaDireito,
                                  String titulo, String descricao) {
        this.assistido = assistido;
        this.areaDireito = areaDireito;
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public void atribuirNumero(String numero) {
        if (this.numero != null) {
            throw new IllegalStateException("Número já atribuído");
        }
        this.numero = numero;
    }

    public void atualizar(String titulo, String descricao, AreaDireito areaDireito) {
        validarNaoEncerrado();
        this.titulo = titulo;
        this.descricao = descricao;
        this.areaDireito = areaDireito;
    }

    public void iniciarAndamento() {
        validarNaoEncerrado();
        this.status = StatusProcessoAdministrativo.EM_ANDAMENTO;
    }

    public void encerrar(MotivoEncerramento motivo, String observacao) {
        validarNaoEncerrado();
        if (motivo == null) {
            throw new RegraDeNegocioException("Informe o motivo do encerramento");
        }
        boolean semObservacao = observacao == null || observacao.isBlank();
        if (motivo == MotivoEncerramento.OUTRO && semObservacao) {
            throw new RegraDeNegocioException("Descreva o motivo do encerramento");
        }
        this.status = StatusProcessoAdministrativo.ENCERRADO;
        this.encerradoEm = LocalDateTime.now();
        this.motivoEncerramento = motivo;
        this.observacaoEncerramento = semObservacao ? null : observacao.strip();
    }

    public void reabrir() {
        if (!isEncerrado()) {
            throw new RegraDeNegocioException("Apenas processos encerrados podem ser reabertos");
        }

        this.status = StatusProcessoAdministrativo.EM_ANDAMENTO;
        this.encerradoEm = null;
        this.motivoEncerramento = null;
        this.observacaoEncerramento = null;
    }

    public boolean isEncerrado() {
        return status == StatusProcessoAdministrativo.ENCERRADO;
    }

    private void validarNaoEncerrado() {
        if (isEncerrado()) {
            throw new RegraDeNegocioException("Processo administrativo encerrado não pode ser alterado");
        }
    }
}
