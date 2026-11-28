import { z } from 'zod';
import { idSelect } from '@/schemas/campos';

/**
 * Na troca (já existe responsável vigente) o motivo é obrigatório, como no back.
 * Na primeira alocação o motivo não se aplica.
 */
export const criarAlocacaoSchema = (exigeMotivo: boolean) => {
  const motivo = z.string().trim().max(500, 'Use no máximo 500 caracteres');
  return z.object({
    responsavelId: idSelect('Selecione o responsável'),
    motivoTroca: exigeMotivo
      ? motivo.min(1, 'Informe o motivo da troca')
      : motivo,
    reatribuirDemandasAbertas: z.boolean(),
  });
};

type AlocacaoSchema = ReturnType<typeof criarAlocacaoSchema>;
export type AlocacaoFormInput = z.input<AlocacaoSchema>;
export type AlocacaoFormData = z.output<AlocacaoSchema>;
