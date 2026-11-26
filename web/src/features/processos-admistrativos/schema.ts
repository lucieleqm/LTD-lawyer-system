import { idSelect, textoObrigatorio, textoOpcional } from '@/schemas/campos';
import { vazioParaUndefined } from '@/utils/zodHelpers';
import { z } from 'zod';
import { MOTIVO_ENCERRAMENTO } from './constants';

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

export const encerrarProcessoAdministrativoSchema = z.object({
  motivo: z.enum(MOTIVO_ENCERRAMENTO, {
    error: 'Selecione um motivo de encerramento',
  }),
  observacao: textoOpcional(1000),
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

export type CriarProcessoAdministrativoRequest = z.infer<
  typeof criarProcessoAdministrativoSchema
>;
export type AtualizarProcessoAdministrativoRequest = z.infer<
  typeof atualizarProcessoAdministrativoSchema
>;
export type EncerrarProcessoAdministrativoRequest = z.infer<
  typeof encerrarProcessoAdministrativoSchema
>;
export type ProcessoAdministrativoFiltroForm = z.infer<
  typeof processoAdministrativoFiltroSchema
>;
