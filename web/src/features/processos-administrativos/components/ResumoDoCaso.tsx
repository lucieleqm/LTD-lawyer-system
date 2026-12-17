import { Box, Grid, Spoiler, Text } from '@mantine/core';
import { DetailField, DetailSection } from '@/components/ui/detail';
import type { ProcessoAdministrativo } from '../types';

export function ResumoCaso({ processo }: { processo: ProcessoAdministrativo }) {
  return (
    <DetailSection title="Informações Gerais">
      <DetailField
        label="Número do Processo Administrativo"
        value={processo.numero}
        span={{ base: 12, sm: 4 }}
      />
      <DetailField
        label="Assistido"
        value={processo.assistido.nome}
        span={{ base: 12, sm: 4 }}
      />
      <DetailField
        label="Área do Direito"
        value={processo.areaDireito.nome}
        span={{ base: 12, sm: 4 }}
      />

      {processo.descricao && (
        <Grid.Col span={12}>
          <Box>
            <Text size="sm" c="dimmed" mb={4}>
              Descrição
            </Text>
            <Spoiler
              maxHeight={42}
              hideLabel="Ocultar"
              showLabel="Mostrar mais"
            >
              <Text size="sm">{processo.descricao}</Text>
            </Spoiler>
          </Box>
        </Grid.Col>
      )}
    </DetailSection>
  );
}
