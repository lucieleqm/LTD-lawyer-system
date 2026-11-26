package com.advocacia.estacio.shared.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

/**
 * Base para entidades que podem ser inativadas: continuam no banco e ligadas
 * ao histórico, mas deixam de aparecer em buscas de seleção e de receber
 * novos vínculos.
 *
 * <p>Use em cadastros de referência (área do direito, tribunal, órgão julgador)
 * e em entidades sem usuário próprio (assistido). Não use em entidades com
 * ciclo de vida próprio ({@code status}), em registros históricos imutáveis
 * (tramitação, movimentação) nem em quem depende de {@code Usuario.status}.</p>
 *
 * <p>Exclusão física continua possível, mas só quando nada referencia o registro
 * (a FK do banco é a trava).</p>
 */
@MappedSuperclass
@Getter
public abstract class EntidadeInativavel extends EntidadeBase {

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }
}