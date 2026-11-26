import { z } from 'zod';
import { cep, opcional, textoObrigatorio, textoOpcional } from './campos';

export const enderecoSchema = z.object({
  logradouro: textoObrigatorio(),
  numero: textoObrigatorio(),
  bairro: textoObrigatorio(),
  cidade: textoObrigatorio(),
  cep: cep,
  complemento: textoOpcional(),
});

export type EnderecoInput = z.infer<typeof enderecoSchema>;
