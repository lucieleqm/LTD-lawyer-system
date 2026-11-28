package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "tbl_processo_judicial", indexes = {
        @Index(name = "idx_proc_jud_proc_adm", columnList = "processo_administrativo_id"),
        @Index(name = "idx_proc_jud_orgao", columnList = "orgao_julgador_id"),
        @Index(name = "idx_proc_jud_area", columnList = "area_direito_id"),
        @Index(name = "idx_proc_jud_status", columnList = "status")
})
@Getter
public class ProcessoJudicial extends EntidadeBase {

    @Column(name = "numero_pje", nullable = false, unique = true, length = 25)
    private String numeroPje;  // 0000000-00.0000.0.00.0000

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_administrativo_id", nullable = false, updatable = false)
    private ProcessoAdministrativo processoAdministrativo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_direito_id", nullable = false)
    private AreaDireito areaDireito;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orgao_julgador_id", nullable = false)
    private OrgaoJulgador orgaoJulgador;

    @Column(name = "data_distribuicao")
    private LocalDate dataDistribuicao;

    @Column(length = 255)
    private String assunto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusProcessoJudicial status = StatusProcessoJudicial.TRAMITANDO;

    @OneToMany(mappedBy = "processoJudicial", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParteEnvolvida> partesEnvolvidas = new ArrayList<>();

    protected ProcessoJudicial() {
    }

    @Builder
    public ProcessoJudicial(String numeroPje, ProcessoAdministrativo processoAdministrativo,
                            AreaDireito areaDireito, OrgaoJulgador orgaoJulgador,
                            LocalDate dataDistribuicao, String assunto) {
        this.numeroPje = numeroPje;
        this.processoAdministrativo = processoAdministrativo;
        this.areaDireito = areaDireito;
        this.orgaoJulgador = orgaoJulgador;
        this.dataDistribuicao = dataDistribuicao;
        this.assunto = assunto;
    }

    /** Dados processuais. Troca de órgão é comum (redistribuição); o número só se corrige. */
    public void atualizarDadosProcessuais(String numeroPje, AreaDireito areaDireito,
                                          OrgaoJulgador orgaoJulgador, LocalDate dataDistribuicao,
                                          String assunto) {
        this.numeroPje = numeroPje;
        this.areaDireito = areaDireito;
        this.orgaoJulgador = orgaoJulgador;
        this.dataDistribuicao = dataDistribuicao;
        this.assunto = assunto;
    }

    /** A situação vem do tribunal: alguém registra o que aconteceu, sem fluxo de transições. */
    public void alterarStatus(StatusProcessoJudicial novo) {
        if (novo == this.status) {
            throw new RegraDeNegocioException("O processo já está com esta situação");
        }
        this.status = novo;
    }

    public void adicionarParte(ParteEnvolvida parte) {
        parte.vincular(this);
        this.partesEnvolvidas.add(parte);
    }

    public void adicionarParteEnvolvida(ParteEnvolvida parte) {
        this.partesEnvolvidas.add(parte);
        parte.setProcessoJudicial(this);
    }

    /** Substitui todas as partes (orphanRemoval apaga as que saíram). */
    public void substituirPartes(List<ParteEnvolvida> novas) {
        this.partesEnvolvidas.clear();
        if (novas != null) {
            novas.forEach(this::adicionarParte);
        }
    }

    public List<ParteEnvolvida> getPartesEnvolvidas() {
        return Collections.unmodifiableList(partesEnvolvidas);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numeroPje);
    }
}
