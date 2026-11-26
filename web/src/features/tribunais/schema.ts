import { textoObrigatorio } from '@/schemas/campos';
import z from 'zod';
import { ESFERA_JUSTICA } from './constants';

export const dadosBaseSchema = z.object({
  nome: textoObrigatorio(120),
  sigla: textoObrigatorio(10),
  esfera: z.enum(ESFERA_JUSTICA, { error: 'Selecione uma esfera' }),
});

export const criarTribunalSchema = dadosBaseSchema;
export const atualizarTribunalSchema = dadosBaseSchema;

export type CriarTribunalRequest = z.infer<typeof criarTribunalSchema>;
export type AtualizarTribunalRequest = z.infer<typeof atualizarTribunalSchema>;
