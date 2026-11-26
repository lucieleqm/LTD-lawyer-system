import { ESTADO_CIVIL } from '@/constants/estadoCivil';
import {
  email,
  opcional,
  telefone,
  textoObrigatorio,
  textoOpcional,
} from '@/schemas/campos';
import { enderecoSchema } from '@/schemas/endereco.schema';
import { tratarEnderecoOpcional } from '@/utils/zodHelpers';
import z from 'zod';

const dadosBaseSchema = z.object({
  nome: textoObrigatorio(255),
  matricula: textoObrigatorio(20),
  telefone: opcional(telefone),
  email: opcional(email),
  profissao: textoOpcional(100),
  nacionalidade: textoOpcional(100),
  naturalidade: textoOpcional(100),
  estadoCivil: opcional(
    z.enum(ESTADO_CIVIL, { error: 'Selecione um estado civil' }),
  ),
  endereco: z.preprocess(tratarEnderecoOpcional, enderecoSchema.optional()),
});

export const criarAssistidoSchema = dadosBaseSchema;
export const atualizarAssistidoSchema = dadosBaseSchema;

export type CriarAssistidoRequest = z.infer<typeof criarAssistidoSchema>;
export type AtualizarAssistidoRequest = z.infer<
  typeof atualizarAssistidoSchema
>;
