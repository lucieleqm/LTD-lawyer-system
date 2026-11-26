package com.advocacia.estacio.modules.judicial.processojudicial;

import lombok.Getter;

@Getter
public enum StatusProcessoJudicial {
	
	TRAMITANDO("Tramitando"),
	SUSPENSO("Suspenso"),
	ARQUIVADO("Arquivado"),
	TODOS("Todos");

	private final String descricao;

	StatusProcessoJudicial(String descricao) { this.descricao = descricao; }
}
