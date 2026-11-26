import { idSelect, textoObrigatorio } from '@/schemas/campos';
import z from 'zod';

export const orgaoJulgadorSchema = z.object({
  nome: textoObrigatorio(120),
  tribunalId: idSelect('Selecione um tribunal'),

  instancia: z
    .number({ error: 'A instância é obrigatória' })
    .int('A instância deve ser um número inteiro')
    .min(1, 'A instância é obrigatória')
    .max(3, 'Instância inválida'),
});

export type OrgaoJulgadorRequest = z.infer<typeof orgaoJulgadorSchema>;
