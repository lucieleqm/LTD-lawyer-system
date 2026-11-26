import { textoObrigatorio } from '@/schemas/campos';
import z from 'zod';

export const areaDireitoSchema = z.object({
  nome: textoObrigatorio(120),
});

export type AreaDireitoRequest = z.infer<typeof areaDireitoSchema>;
