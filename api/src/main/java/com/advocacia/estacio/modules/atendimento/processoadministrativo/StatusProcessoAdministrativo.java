package com.advocacia.estacio.modules.atendimento.processoadministrativo;

public enum StatusProcessoAdministrativo {
    ABERTO,         // triagem: pode ainda não ter equipe
    EM_ANDAMENTO,   // exige professor responsável alocado
    ENCERRADO
}
