import { useEffect } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  Button,
  Group,
  Modal,
  Select,
  Stack,
  Text,
  Textarea,
} from '@mantine/core';
import { notifications } from '@mantine/notifications';
import { motivoEncerramentoLabel } from '../constants';
import {
  encerramentoSchema,
  type EncerramentoFormData,
} from '../schemas/processoAdministativoschema';
import { processoAdministrativosService } from '../services/processosAdministrativosService';

const OPCOES = Object.entries(motivoEncerramentoLabel).map(
  ([value, label]) => ({ value, label }),
);

interface EncerrarCasoModalProps {
  opened: boolean;
  onClose: () => void;
  processoId: number;
  onSucesso: () => void;
}

export function EncerrarCasoModal({
  opened,
  onClose,
  processoId,
  onSucesso,
}: EncerrarCasoModalProps) {
  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<EncerramentoFormData>({
    resolver: zodResolver(encerramentoSchema),
    defaultValues: { observacao: '' },
  });

  useEffect(() => {
    if (opened) reset();
  }, [opened, reset]);

  const onSubmit = handleSubmit(async (data) => {
    await processoAdministrativosService.encerrar(processoId, {
      motivo: data.motivo,
      observacao: data.observacao || undefined,
    });
    notifications.show({
      color: 'green',
      message: 'Caso encerrado com sucesso',
    });
    onSucesso();
    onClose();
  });

  return (
    <Modal opened={opened} onClose={onClose} title="Encerrar caso">
      <form onSubmit={onSubmit} noValidate>
        <Stack gap="sm">
          <Text size="sm" c="dimmed">
            O caso só pode ser encerrado quando não houver demandas em aberto.
          </Text>
          <Controller
            name="motivo"
            control={control}
            render={({ field }) => (
              <Select
                label="Motivo do encerramento"
                placeholder="Selecione o motivo"
                data={OPCOES}
                withAsterisk
                error={errors.motivo?.message}
                value={field.value ?? null}
                onChange={field.onChange}
              />
            )}
          />
          <Textarea
            label="Observação"
            autosize
            minRows={3}
            error={errors.observacao?.message}
            {...register('observacao')}
          />
          <Group justify="flex-end" mt="md">
            <Button variant="default" onClick={onClose}>
              Cancelar
            </Button>
            <Button type="submit" color="red" loading={isSubmitting}>
              Encerrar caso
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
