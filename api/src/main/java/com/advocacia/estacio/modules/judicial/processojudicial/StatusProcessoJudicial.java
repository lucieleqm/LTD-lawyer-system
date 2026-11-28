package com.advocacia.estacio.modules.judicial.processojudicial;

import lombok.Getter;

/** Situação do processo no tribunal.*/
@Getter
public enum StatusProcessoJudicial {
	
	TRAMITANDO("Tramitando"),
	SUSPENSO("Suspenso"),
	ARQUIVADO("Arquivado"),
	EXTINTO("Extinto");

	private final String descricao;

	StatusProcessoJudicial(String descricao) { this.descricao = descricao; }
}
