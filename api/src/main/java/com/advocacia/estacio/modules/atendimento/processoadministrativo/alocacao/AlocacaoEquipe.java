package com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.atendimento.processoadministrativo.ProcessoAdministrativo;
import com.advocacia.estacio.modules.identidade.pessoa.Pessoa;
import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.membros.professor.Professor;
import com.advocacia.estacio.shared.entity.EntidadeBase;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Responsável (professor ou advogado) por um processo administrativo, com período.
 *
 * <p>Vigente = {@code fim} nulo. Só pode haver uma alocação vigente por
 * (processo, papel); o banco garante isso com a coluna gerada
 * {@code vigente_chave} + índice único (veja o script SQL).</p>
 *
 * <p>Alocações nunca são editadas: trocar o responsável fecha a vigente
 * e abre outra, preservando o histórico.</p>
 */
@Entity
@Table(name = "tbl_alocacao_equipe",
        indexes = {
        @Index(name = "idx_alocacao_processo_papel_encerrado",
                columnList = "processo_administrativo_id, papel, encerrado_em"),
        @Index(name = "idx_alocacao_professor", columnList = "professor_id"),
        @Index(name = "idx_alocacao_advogado", columnList = "advogado_id")
})
@Getter
public class AlocacaoEquipe extends EntidadeBase {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "processo_administrativo_id", nullable = false, updatable = false)
    private ProcessoAdministrativo processoAdministrativo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private PapelCaso papel;

    // exatamente um dos dois é preenchido, conforme o papel
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id", updatable = false)
    private Professor professor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advogado_id", updatable = false)
    private Advogado advogado;

    @Column(name = "encerrado_em")
    private LocalDateTime encerradoEm;

    @Column(name = "motivo_troca", length = 500)
    private String motivoTroca;

    protected AlocacaoEquipe() {
    }

    private AlocacaoEquipe(ProcessoAdministrativo processo, PapelCaso papel,
                           Professor professor, Advogado advogado) {
        this.processoAdministrativo = processo;
        this.papel = papel;
        this.professor = professor;
        this.advogado = advogado;
    }

    public static AlocacaoEquipe doProfessor(ProcessoAdministrativo processo,
                                             Professor professor) {
        return new AlocacaoEquipe(processo, PapelCaso.PROFESSOR, professor, null);
    }

    public static AlocacaoEquipe doAdvogado(ProcessoAdministrativo processo,
                                            Advogado advogado) {
        return new AlocacaoEquipe(processo, PapelCaso.ADVOGADO, null, advogado);
    }

    public void encerrar(LocalDateTime encerradoEm, String motivo) {
        if (!isVigente()) {
            throw new RegraDeNegocioException("Esta alocação já foi encerrada");
        }
        this.encerradoEm = encerradoEm;
        this.motivoTroca = (motivo == null || motivo.isBlank()) ? null : motivo.strip();
    }

    public boolean isVigente() {
        return encerradoEm == null;
    }

    /** A pessoa por trás do papel, independente de ser professor ou advogado. */
    public Pessoa getPessoaResponsavel() {
        return papel == PapelCaso.PROFESSOR ? professor.getPessoa() : advogado.getPessoa();
    }
}
