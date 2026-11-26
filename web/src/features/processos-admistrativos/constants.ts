export const MOTIVO_ENCERRAMENTO = {
  CONCLUIDO_COM_EXITO: 'CONCLUIDO_COM_EXITO',
  CONCLUIDO_SEM_EXITO: 'CONCLUIDO_SEM_EXITO',
  ACORDO: 'ACORDO',
  DESISTENCIA_ASSISTIDO: 'DESISTENCIA_ASSISTIDO',
  ABANDONO: 'ABANDONO', // assistido deixou de comparecer ou responder
  ENCAMINHADO_EXTERNO: 'ENCAMINHADO_EXTERNO', // enviado à Defensoria, outro núcleo etc
  OUTRO: 'OUTRO',
} as const;

export type MotivoEncerramento =
  (typeof MOTIVO_ENCERRAMENTO)[keyof typeof MOTIVO_ENCERRAMENTO];

export const motivoEncerramentoLabel: Record<MotivoEncerramento, string> = {
  [MOTIVO_ENCERRAMENTO.CONCLUIDO_COM_EXITO]: 'Concluído com sucesso',
  [MOTIVO_ENCERRAMENTO.CONCLUIDO_SEM_EXITO]: 'Concluído sem sucesso',
  [MOTIVO_ENCERRAMENTO.ACORDO]: 'Acordo',
  [MOTIVO_ENCERRAMENTO.DESISTENCIA_ASSISTIDO]: 'Desistência do assistido',
  [MOTIVO_ENCERRAMENTO.ABANDONO]: 'Abandono',
  [MOTIVO_ENCERRAMENTO.ENCAMINHADO_EXTERNO]: 'Encaminhado externamente',
  [MOTIVO_ENCERRAMENTO.OUTRO]: 'Outro',
};

// ==========================================
// STATUS DO PROCESSO ADMINISTRATIVO
// ==========================================

export const STATUS_PROCESSO_ADMINISTRATIVO = {
  ABERTO: 'ABERTO', // triagem: pode ainda não ter equipe
  EM_ANDAMENTO: 'EM_ANDAMENTO', // exige professor responsável alocado
  ENCERRADO: 'ENCERRADO',
};

export type StatusProcessoAdministrativo =
  (typeof STATUS_PROCESSO_ADMINISTRATIVO)[keyof typeof STATUS_PROCESSO_ADMINISTRATIVO];

export const statusProcessoAdministrativoLabel: Record<
  StatusProcessoAdministrativo,
  string
> = {
  [STATUS_PROCESSO_ADMINISTRATIVO.ABERTO]: 'Aberto',
  [STATUS_PROCESSO_ADMINISTRATIVO.EM_ANDAMENTO]: 'Em andamento',
  [STATUS_PROCESSO_ADMINISTRATIVO.ENCERRADO]: 'Encerrado',
};
