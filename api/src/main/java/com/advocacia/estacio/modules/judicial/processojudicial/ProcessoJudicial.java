package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireito;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.membros.estagiario.Estagiario;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "tbl_processo_judicial")
@Getter
public class ProcessoJudicial extends EntidadeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_processo", unique = true, nullable = false, length = 50)
    private String numeroProcesso;

    @Column(name = "numero_pje", unique = true, length = 50)
    private String numeroPje;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_administrativo_id", nullable = false, updatable = false)
    private ProcessoAdministrativo processoAdministrativo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_direito_id", nullable = false)
    private AreaDireito areaDireito;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orgao_julgador_id", nullable = false)
    private OrgaoJulgador orgaoJulgador;

    @Column(name = "data_distribuicao")
    private LocalDate dataDistribuicao;

    private String assunto;

    @OneToMany(mappedBy = "processoJudicial", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParteEnvolvida> partesEnvolvidas = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusProcessoJudicial status = StatusProcessoJudicial.TRAMITANDO;

    protected ProcessoJudicial() {
    }

    public void adicionarParteEnvolvida(ParteEnvolvida parte) {
        this.partesEnvolvidas.add(parte);
        parte.setProcessoJudicial(this);
    }

    public void atualizarPartesEnvolvidas(List<ParteEnvolvida> novasPartes) {
        this.partesEnvolvidas.clear();
        if (novasPartes != null) {
            novasPartes.forEach(this::adicionarParteEnvolvida);
        }
    }

    /**
     * Gera e atribui o número de identificação interno a este processo.
     * A geração baseia-se na data atual e num número sequencial fornecido.
     *
     * O formato gerado segue o padrão: AAAA.DDMM.XXXX (Ex: 2026.0810.0015).
     *
     * @param sequencial O número sequencial único gerado pelo banco de dados.
     * @throws IllegalStateException se o sequencial fornecido for nulo.
     */
    public void atribuirNumeroDeProcesso(Long sequencial) {
        if (sequencial == null) {
            throw new IllegalStateException("O sequencial não pode ser nulo.");
        }

        String dataFormatada = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy.ddMM"));
        this.numeroProcesso = String.format("%s.%04d", dataFormatada, sequencial);
    }

    public void atualizarDados(String numeroPje, ProcessoAdministrativo processoAdministrativo,
                               AreaDireito areaDireito, OrgaoJulgador orgaoJulgador, String assunto,
                               StatusProcessoJudicial status, LocalDate prazoFinal) {

        this.numeroPje = numeroPje;
        this.areaDireito = areaDireito;
        this.assunto = assunto;
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProcessoJudicial processoJudicial)) return false;
        return numeroProcesso != null && Objects.equals(numeroProcesso, processoJudicial.getNumeroProcesso());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numeroProcesso);
    }

    @Builder

    public ProcessoJudicial(String numeroPje, ProcessoAdministrativo processoAdministrativo,
                            AreaDireito areaDireito, OrgaoJulgador orgaoJulgador, LocalDate dataDistribuicao,
                            String assunto, List<ParteEnvolvida> partesEnvolvidas, StatusProcessoJudicial status) {

        this.numeroPje = numeroPje;
        this.processoAdministrativo = processoAdministrativo;
        this.areaDireito = areaDireito;
        this.orgaoJulgador = orgaoJulgador;
        this.dataDistribuicao = dataDistribuicao;
        this.assunto = assunto;
        this.partesEnvolvidas = partesEnvolvidas;
        this.status = status;
    }
}
