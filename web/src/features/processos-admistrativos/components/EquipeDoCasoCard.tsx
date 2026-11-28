import { Anchor, Badge, Button, Grid, Group, Stack, Text } from '@mantine/core';
import { DetailSection } from '@/components/ui/detail';
import { formatarData } from '@/utils/formatters';
import { papelCasoLabel } from '../constants';
import type { EquipeAtual, PapelCaso, ResponsavelAlocado } from '../types';
import { IconHistory } from '@tabler/icons-react';

interface EquipeDoCasoCardProps {
  equipe: EquipeAtual;
  podeAlocar: boolean;
  onAlocar: (papel: PapelCaso) => void;
  onVerHistorico?: () => void;
}

const PAPEIS: PapelCaso[] = ['PROFESSOR', 'ADVOGADO'];

export function EquipeDoCasoCard({
  equipe,
  podeAlocar,
  onAlocar,
  onVerHistorico,
}: EquipeDoCasoCardProps) {
  const responsaveis: Record<PapelCaso, ResponsavelAlocado | null> = {
    PROFESSOR: equipe.professor,
    ADVOGADO: equipe.advogado,
  };

  return (
    <DetailSection title="Equipe do caso">
      <Grid.Col span={12}>
        <Text size="sm" c="dimmed">
          Quem responde pelo caso hoje. Novas demandas já nascem com estes
          responsáveis.
        </Text>
      </Grid.Col>

      <Grid.Col span={12}>
        <Stack gap="sm">
          {PAPEIS.map((papel) => (
            <LinhaResponsavel
              key={papel}
              papel={papel}
              responsavel={responsaveis[papel]}
              podeAlocar={podeAlocar}
              onAlocar={() => onAlocar(papel)}
            />
          ))}
        </Stack>
      </Grid.Col>

      {onVerHistorico && (
        <Grid.Col span={12}>
          <Anchor
            component="button"
            type="button"
            size="sm"
            c="institucional.7"
            underline="hover"
            onClick={onVerHistorico}
          >
            <Group gap={6} wrap="nowrap">
              <IconHistory size={15} />
              <span>Ver histórico da equipe</span>
            </Group>
          </Anchor>
        </Grid.Col>
      )}
    </DetailSection>
  );
}

interface LinhaResponsavelProps {
  papel: PapelCaso;
  responsavel: ResponsavelAlocado | null;
  podeAlocar: boolean;
  onAlocar: () => void;
}

function LinhaResponsavel({
  papel,
  responsavel,
  podeAlocar,
  onAlocar,
}: LinhaResponsavelProps) {
  const rotulo = papelCasoLabel[papel];

  return (
    <Group justify="space-between" wrap="nowrap">
      <div>
        <Text size="xs" c="dimmed">
          {rotulo}
        </Text>
        {responsavel ? (
          <Text size="sm">
            <b>{responsavel.nome}</b>{' '}
            <Text span size="xs" c="dimmed">
              desde {formatarData(responsavel.desde, 'somente-data')}
            </Text>
          </Text>
        ) : (
          <Badge color="yellow" variant="light">
            Sem {rotulo.toLowerCase()} alocado
          </Badge>
        )}
      </div>

      {podeAlocar && (
        <Button variant={responsavel ? 'default' : 'filled'} onClick={onAlocar}>
          {responsavel ? 'Trocar' : `Alocar ${rotulo.toLowerCase()}`}
        </Button>
      )}
    </Group>
  );
}
