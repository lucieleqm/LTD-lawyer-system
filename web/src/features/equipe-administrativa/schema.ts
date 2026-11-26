import { ROLE } from '@/constants/roles';
import { email, opcional, telefone, textoObrigatorio } from '@/schemas/campos';
import z from 'zod';

export const dadosBaseSchema = z.object({
  nome: textoObrigatorio(255),
  telefone: opcional(telefone),
});

export const criarAdministrativoSchema = dadosBaseSchema.extend({
  email: email,
  senha: z.string().min(6, 'Senha deve ter ao menos 6 caracteres'),
  role: z.enum(ROLE, { error: 'Selecione um cargo' }),
});

export type CriarAdministrativoRequest = z.infer<
  typeof criarAdministrativoSchema
>;
