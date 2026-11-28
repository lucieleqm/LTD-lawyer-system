import { MSG_VALIDACAO as MSG } from '@/constants/mensagens';
import z, { ZodType } from 'zod';

const digitos = (v: string) => v.replace(/\D/g, '');

export const opcional = <T extends ZodType>(schema: T) =>
  z
    .union([z.literal(''), schema])
    .transform((v) => (v === '' ? undefined : v))
    .optional();

export const idSelect = (msg: string) =>
  z.coerce.number({ error: msg }).int(msg).positive(msg);

export const textoObrigatorio = (max = 120) =>
  z.string().trim().min(1, MSG.obrigatorio).max(max, MSG.maxCaracteres(max));

export const textoOpcional = (max = 255) =>
  opcional(z.string().trim().max(max, MSG.maxCaracteres(max)));

export const telefone = z
  .string({ error: MSG.obrigatorio })
  .transform(digitos)
  .refine((v) => /^\d{10,11}$/.test(v), MSG.telefoneInvalido);

export const cep = z
  .string({ error: MSG.obrigatorio })
  .transform(digitos)
  .refine((v) => v.length === 8, 'Informe um CEP válido');

export const email = z
  .string({ error: MSG.obrigatorio })
  .trim()
  .toLowerCase()
  .min(1, MSG.obrigatorio)
  .pipe(z.email(MSG.emailInvalido));

export const oab = z
  .string({ error: MSG.obrigatorio })
  .trim()
  .toUpperCase()
  .regex(/^\d{1,6}\/?[A-Z]{2}$/, 'Informe a OAB, ex.: 12345/MA');

export const dataObrigatoria = z.date({ error: MSG.dataInvalida });

export const dataPassada = z
  .date({ error: MSG.dataInvalida })
  .max(new Date(), MSG.dataFutura);

// Campo entrega string ISO "2026-11-03"
export const dataIso = z
  .string({ error: MSG.obrigatorio })
  .regex(/^\d{4}-\d{2}-\d{2}$/, MSG.dataInvalida);
