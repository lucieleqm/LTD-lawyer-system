import { useEffect, useMemo } from 'react';
import { FormProvider, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  Button,
  Checkbox,
  Drawer,
  Group,
  Stack,
  Text,
  Textarea,
} from '@mantine/core';
import { notifications } from '@mantine/notifications';

import { AsyncSelect } from '@/components/ui/form/AsyncSelect';
import { professoresService } from '@/features/professores/services/professoresService';
import { advogadosService } from '@/features/advogados/services/advogadosService';
import type { FetchOptions } from '@/types/sliceResponse';

import { papelCasoLabel } from '../constants';
import {
  criarAlocacaoSchema,
  type AlocacaoFormData,
  type AlocacaoFormInput,
} from '../schemas/alocacaoSchema';
import { processoAdministrativosService } from '../services/processosAdministrativosService';
import type { PapelCaso, ResponsavelAlocado } from '../types';

// Referências estáveis (fora do componente): o AsyncSelect as usa como dependência de efeito.
const buscarOpcoes: Record<PapelCaso, FetchOptions> = {
  PROFESSOR: professoresService.listarOpcoes,
  ADVOGADO: advogadosService.listarOpcoes,
};

interface AlocarResponsavelDrawerProps {
  opened: boolean;
  onClose: () => void;
  processoId: number;
  papel: PapelCaso;
  /** Responsável vigente; nulo na primeira alocação. */
  atual: ResponsavelAlocado | null;
  onSucesso: () => void;
}

export function AlocarResponsavelDrawer({
  opened,
  onClose,
  processoId,
  papel,
  atual,
  onSucesso,
}: AlocarResponsavelDrawerProps) {
  const troca = atual !== null;
  const rotulo = papelCasoLabel[papel].toLowerCase();
  const schema = useMemo(() => criarAlocacaoSchema(troca), [troca]);

  const form = useForm<AlocacaoFormInput, unknown, AlocacaoFormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      responsavelId: '',
      motivoTroca: '',
      reatribuirDemandasAbertas: true,
    },
  });
  const { register, handleSubmit, reset, formState } = form;

  useEffect(() => {
    if (opened) reset();
  }, [opened, reset]);

  const onSubmit = handleSubmit(async (data) => {
    await processoAdministrativosService.alocar(processoId, {
      papel,
      responsavelId: data.responsavelId,
      motivoTroca: data.motivoTroca || undefined,
      reatribuirDemandasAbertas: troca && data.reatribuirDemandasAbertas,
    });
    notifications.show({
      color: 'green',
      message: troca
        ? 'Responsável trocado com sucesso'
        : 'Responsável alocado com sucesso',
    });
    onSucesso();
    onClose();
  });

  return (
    <Drawer
      opened={opened}
      onClose={onClose}
      position="right"
      title={troca ? `Trocar ${rotulo} responsável` : `Alocar ${rotulo}`}
    >
      <FormProvider {...form}>
        <form onSubmit={onSubmit} noValidate>
          <Stack gap="sm">
            {troca && (
              <Text size="sm" c="dimmed">
                Atual: {atual.nome}
              </Text>
            )}

            <AsyncSelect
              name="responsavelId"
              label={troca ? `Novo ${rotulo}` : papelCasoLabel[papel]}
              fetchData={buscarOpcoes[papel]}
              withAsterisk
            />

            {troca && (
              <>
                <Textarea
                  label="Motivo da troca"
                  withAsterisk
                  minRows={3}
                  autosize
                  error={formState.errors.motivoTroca?.message}
                  {...register('motivoTroca')}
                />
                <Checkbox
                  label="Levar as demandas em aberto para o novo responsável"
                  {...register('reatribuirDemandasAbertas')}
                />
                <Text size="xs" c="dimmed">
                  A alocação atual é encerrada e a nova é aberta. O histórico da
                  equipe é mantido, e demandas já finalizadas não mudam.
                </Text>
              </>
            )}

            <Group justify="flex-end" mt="md">
              <Button variant="default" onClick={onClose}>
                Cancelar
              </Button>
              <Button type="submit" loading={formState.isSubmitting}>
                {troca ? 'Confirmar troca' : 'Alocar'}
              </Button>
            </Group>
          </Stack>
        </form>
      </FormProvider>
    </Drawer>
  );
}
