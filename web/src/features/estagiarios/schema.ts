import { z } from 'zod';
import { PERIODO_ESTAGIO } from './constants';
import { opcional, telefone, textoObrigatorio } from '@/schemas/campos';

const dadosBaseSchema = z.object({
  nome: textoObrigatorio(255),
  telefone: opcional(telefone),
  email: textoObrigatorio(255).email('E-mail inválido'),
  matricula: textoObrigatorio(50),
  periodoEstagio: z.enum(PERIODO_ESTAGIO, {
    error: 'Selecione um período',
  }),
});

// criar = dados base + acesso ao sistema
export const criarEstagiarioSchema = dadosBaseSchema.extend({
  senha: z.string().min(6, 'Senha deve ter ao menos 6 caracteres'),
});

export const atualizarEstagiarioSchema = dadosBaseSchema;

export type CriarEstagiarioRequest = z.infer<typeof criarEstagiarioSchema>;
export type AtualizarEstagiarioRequest = z.infer<
  typeof atualizarEstagiarioSchema
>;
