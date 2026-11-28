import { PapelCaso } from './types';

// export const MOTIVO_ENCERRAMENTO = {
//   CONCLUIDO_COM_EXITO: 'CONCLUIDO_COM_EXITO',
//   CONCLUIDO_SEM_EXITO: 'CONCLUIDO_SEM_EXITO',
//   ACORDO: 'ACORDO',
//   DESISTENCIA_ASSISTIDO: 'DESISTENCIA_ASSISTIDO',
//   ABANDONO: 'ABANDONO', // assistido deixou de comparecer ou responder
//   ENCAMINHADO_EXTERNO: 'ENCAMINHADO_EXTERNO', // enviado à Defensoria, outro núcleo etc
//   OUTRO: 'OUTRO',
// } as const;

// export type MotivoEncerramento =
//   (typeof MOTIVO_ENCERRAMENTO)[keyof typeof MOTIVO_ENCERRAMENTO];

// export const motivoEncerramentoLabel: Record<MotivoEncerramento, string> = {
//   [MOTIVO_ENCERRAMENTO.CONCLUIDO_COM_EXITO]: 'Concluído com sucesso',
//   [MOTIVO_ENCERRAMENTO.CONCLUIDO_SEM_EXITO]: 'Concluído sem sucesso',
//   [MOTIVO_ENCERRAMENTO.ACORDO]: 'Acordo',
//   [MOTIVO_ENCERRAMENTO.DESISTENCIA_ASSISTIDO]: 'Desistência do assistido',
//   [MOTIVO_ENCERRAMENTO.ABANDONO]: 'Abandono',
//   [MOTIVO_ENCERRAMENTO.ENCAMINHADO_EXTERNO]: 'Encaminhado externamente',
//   [MOTIVO_ENCERRAMENTO.OUTRO]: 'Outro',
// };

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

export const statusProcessoAdministrativoColor: Record<
  StatusProcessoAdministrativo,
  string
> = {
  [STATUS_PROCESSO_ADMINISTRATIVO.ABERTO]: 'yellow',
  [STATUS_PROCESSO_ADMINISTRATIVO.EM_ANDAMENTO]: 'institucional',
  [STATUS_PROCESSO_ADMINISTRATIVO.ENCERRADO]: 'gray',
};

export const papelCasoLabel: Record<PapelCaso, string> = {
  PROFESSOR: 'Professor',
  ADVOGADO: 'Advogado',
};

export const MOTIVOS_ENCERRAMENTO = [
  'CONCLUIDO_COM_EXITO',
  'CONCLUIDO_SEM_EXITO',
  'ACORDO',
  'DESISTENCIA_ASSISTIDO',
  'ABANDONO',
  'ENCAMINHADO_EXTERNO',
  'OUTRO',
] as const;

export type MotivoEncerramento = (typeof MOTIVOS_ENCERRAMENTO)[number];

export const motivoEncerramentoLabel: Record<MotivoEncerramento, string> = {
  CONCLUIDO_COM_EXITO: 'Concluído com êxito',
  CONCLUIDO_SEM_EXITO: 'Concluído sem êxito',
  ACORDO: 'Acordo',
  DESISTENCIA_ASSISTIDO: 'Desistência do assistido',
  ABANDONO: 'Abandono',
  ENCAMINHADO_EXTERNO: 'Encaminhado a outro órgão',
  OUTRO: 'Outro',
};
