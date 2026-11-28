import { PapelNoProcesso, StatusProcessoJudicial } from './enums';

export const papelNoProcessoLabel: Record<PapelNoProcesso, string> = {
  AUTOR_REQUERENTE: 'Autor / Requerente',
  REU_REQUERIDO: 'Réu / Requerido',
  TESTEMUNHA: 'Testemunha',
  JUIZ: 'Juiz',
  LITISCONSORTE_ATIVO: 'Litisconsorte Ativo',
  LITISCONSORTE_PASSIVO: 'Litisconsorte Passivo',
  TERCEIRO_INTERESSADO: 'Terceiro Interessado',
  MINISTERIO_PUBLICO: 'Ministério Público',
  OUTROS: 'Outros',
};

export const statusProcessoJudicialLabel: Record<
  StatusProcessoJudicial,
  string
> = {
  TRAMITANDO: 'Tramitando',
  SUSPENSO: 'Suspenso',
  ARQUIVADO: 'Arquivado',
  EXTINTO: 'Extinto',
};
export const statusProcessoJudicialColor: Record<
  StatusProcessoJudicial,
  string
> = {
  TRAMITANDO: 'green',
  SUSPENSO: 'yellow',
  ARQUIVADO: 'gray',
  EXTINTO: 'red',
};
