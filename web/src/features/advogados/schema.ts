import { email, opcional, telefone, textoObrigatorio } from '@/schemas/campos';
import { enderecoSchema } from '@/schemas/endereco.schema';
import { tratarEnderecoOpcional } from '@/utils/zodHelpers';
import { z } from 'zod';

export const dadosBaseSchema = z.object({
  nome: textoObrigatorio(255),
  telefone: opcional(telefone),
  dataNascimento: z.string(),
  endereco: z.preprocess(tratarEnderecoOpcional, enderecoSchema.optional()),
});

export const criarAdvogadoSchema = dadosBaseSchema.extend({
  email: email,
  senha: z.string().min(6, 'Senha deve ter ao menos 6 caracteres'),
});

export const atualizarAdvogadoSchema = dadosBaseSchema;

export type CriarAdvogadoRequest = z.infer<typeof criarAdvogadoSchema>;
export type AtualizarAdvogadoRequest = z.infer<typeof atualizarAdvogadoSchema>;
