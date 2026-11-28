import {
  dataIso,
  idSelect,
  opcional,
  textoObrigatorio,
  textoOpcional,
} from '@/schemas/campos';
import z from 'zod';
import { PAPEIS_NO_PROCESSO } from './enums';

// O número do PJe segue o padrão unificado do CNJ: NNNNNNN-DD.AAAA.J.TR.OOOO
const NUMERO_PJE = /^\d{7}-\d{2}\.\d{4}\.\d\.\d{2}\.\d{4}$/;

export const parteSchema = z.object({
  nome: textoObrigatorio(255),
  papel: z.enum(PAPEIS_NO_PROCESSO, { error: 'Selecione o papel' }),
  especificacaoPapel: textoOpcional(50),
});

/** Campos do formulário. O processo administrativo vem do contexto da página, não do formulário. */
export const processoJudicialSchema = z.object({
  numeroPje: z
    .string()
    .trim()
    .regex(NUMERO_PJE, 'Use o formato 0000000-00.0000.0.00.0000'),
  areaDireitoId: idSelect('Selecione a área do direito'),
  orgaoJulgadorId: idSelect('Selecione o órgão julgador'),
  dataDistribuicao: opcional(dataIso),
  assunto: textoOpcional(255),
  partes: z.array(parteSchema),
});

export const criarProcessoSchema = processoJudicialSchema;
export const atualizarProcessoSchema = processoJudicialSchema;

export type ParteEnvolvidaRequest = z.infer<typeof parteSchema>;
export type CriarProcessoRequest = z.infer<typeof criarProcessoSchema>;
export type AtualizarProcessoRequest = z.infer<typeof atualizarProcessoSchema>;
