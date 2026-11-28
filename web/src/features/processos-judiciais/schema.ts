import { idSelect, textoObrigatorio, textoOpcional } from '@/schemas/campos';
import { vazioParaUndefined } from '@/utils/zodHelpers';
import z from 'zod';

export const parteEnvolvidaSchema = z.object({
  nome: textoObrigatorio(120),
  papel: textoObrigatorio(100),
  especificacaoPapel: textoOpcional(100),
});

const processoBaseSchema = z.object({
  advogadoId: idSelect('Selecione um advogado'),
  estagiarioId: idSelect('Selecione um estagiário'),
  assistidoId: idSelect('Selecione um assistido'),
  numeroProcessoPje: z.preprocess(vazioParaUndefined, z.string().optional()),
  areaDireito: z.preprocess(vazioParaUndefined, z.string().optional()),
  assunto: z.preprocess(vazioParaUndefined, z.string().optional()),
  vara: z.preprocess(vazioParaUndefined, z.string().optional()),
  tribunal: z.preprocess(vazioParaUndefined, z.string().optional()),
  prazoFinal: z.preprocess(vazioParaUndefined, z.string().optional()),
  partesEnvolvidas: z.array(parteEnvolvidaSchema).optional().default([]),
});

export const criarProcessoSchema = processoBaseSchema;
export const atualizarProcessoSchema = processoBaseSchema;

export type ParteEnvolvidaRequest = z.infer<typeof parteEnvolvidaSchema>;
export type CriarProcessoRequest = z.infer<typeof criarProcessoSchema>;
export type AtualizarProcessoRequest = z.infer<typeof atualizarProcessoSchema>;
