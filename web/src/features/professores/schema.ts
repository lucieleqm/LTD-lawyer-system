import { email, opcional, telefone, textoObrigatorio } from '@/schemas/campos';
import z from 'zod';

export const dadosBaseSchema = z.object({
  nome: textoObrigatorio(255),
  telefone: opcional(telefone),
});

export const criarProfessorSchema = dadosBaseSchema.extend({
  email: email,
  senha: z.string().min(6, 'Senha deve ter ao menos 6 caracteres'),
});

export const atualizarProfessorSchema = dadosBaseSchema;

export type CriarProfessorRequest = z.infer<typeof criarProfessorSchema>;
export type AtualizarProfessorRequest = z.infer<
  typeof atualizarProfessorSchema
>;
