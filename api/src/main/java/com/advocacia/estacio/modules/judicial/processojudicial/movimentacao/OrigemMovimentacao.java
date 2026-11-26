package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

/** Quem praticou o ato que aparece na linha do tempo do processo. */
public enum OrigemMovimentacao {
    PODER_JUDICIARIO,   // despacho, intimação, sentença, juntada pelo tribunal
    NUCLEO              // petição ou ato do próprio NPJ
}
