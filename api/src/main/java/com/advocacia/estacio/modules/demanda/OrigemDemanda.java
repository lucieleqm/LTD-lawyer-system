package com.advocacia.estacio.modules.demanda;

public enum OrigemDemanda {
    ATENDIMENTO,             // nasceu do atendimento ao assistido
    MOVIMENTACAO_JUDICIAL,   // gerada por uma movimentação do tribunal
    INICIATIVA_NUCLEO        // o núcleo percebeu a necessidade (ex.: processo parado)
}

