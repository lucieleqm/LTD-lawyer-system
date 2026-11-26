package com.advocacia.estacio.modules.atendimento.processoadministrativo;

public enum MotivoEncerramento {
    CONCLUIDO_COM_EXITO,
    CONCLUIDO_SEM_EXITO,
    ACORDO,
    DESISTENCIA_ASSISTIDO,
    ABANDONO,               // assistido deixou de comparecer ou responder
    ENCAMINHADO_EXTERNO,    // enviado à Defensoria, outro núcleo etc
    OUTRO                   // exige observação
}
