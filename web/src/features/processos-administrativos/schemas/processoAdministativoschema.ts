import { idSelect, textoObrigatorio, textoOpcional } from '@/schemas/campos';
import { vazioParaUndefined } from '@/utils/zodHelpers';
import { z } from 'zod';
import { MOTIVOS_ENCERRAMENTO } from '../constants';

const optionalString = z.preprocess(vazioParaUndefined, z.string().optional());

export const criarProcessoAdministrativoSchema = z.object({
  assistidoId: idSelect('Selecione um assistido'),
  areaDireitoId: idSelect('Selecione uma área do direito'),
  titulo: textoObrigatorio(200),
  descricao: textoOpcional(5000),
});

export const atualizarProcessoAdministrativoSchema = z.object({
  areaDireitoId: idSelect('Selecione uma área do direito'),
  titulo: textoObrigatorio(200),
  descricao: textoOpcional(5000),
});

export const processoAdministrativoFiltroSchema = z.object({
  numero: optionalString,
  titulo: optionalString,
  status: optionalString,
  assistidoId: z.coerce.number().int().positive().optional(),
  assistidoNome: optionalString,
  areaDireitoId: z.coerce.number().int().positive().optional(),
  criadoDe: optionalString,
  criadoAte: optionalString,
  professorId: z.coerce.number().int().positive().optional(),
  advogadoId: z.coerce.number().int().positive().optional(),
  semProfessor: z.coerce.boolean().optional(),
});

export const encerramentoSchema = z
  .object({
    motivo: z.enum(MOTIVOS_ENCERRAMENTO, { error: 'Selecione o motivo' }),
    observacao: z.string().trim().max(1000, 'Use no máximo 1000 caracteres'),
  })
  // espelha a regra do back: "Outro" exige descrição
  .refine((d) => d.motivo !== 'OUTRO' || d.observacao.length > 0, {
    message: 'Descreva o motivo do encerramento',
    path: ['observacao'],
  });

export type CriarProcessoAdministrativoRequest = z.infer<
  typeof criarProcessoAdministrativoSchema
>;
export type AtualizarProcessoAdministrativoRequest = z.infer<
  typeof atualizarProcessoAdministrativoSchema
>;

export type ProcessoAdministrativoFiltroForm = z.infer<
  typeof processoAdministrativoFiltroSchema
>;
export type EncerramentoFormData = z.infer<typeof encerramentoSchema>;
