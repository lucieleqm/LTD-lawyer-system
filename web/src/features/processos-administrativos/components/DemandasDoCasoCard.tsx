import {
  Anchor,
  Badge,
  Box,
  Button,
  Grid,
  Group,
  Loader,
  Stack,
  Text,
} from '@mantine/core';
import { Link } from 'react-router-dom';
import { DetailSection } from '@/components/ui/detail';
import {
  etapaDemandaColor,
  etapaDemandaLabel,
} from '@/features/demandas/constants';
import type { DemandaListItem } from '@/features/demandas/types';
import { paths } from '@/routes/paths';
import { formatarData } from '@/utils/formatters';

interface DemandasDoCasoCardProps {
  demandas: DemandaListItem[];
  total: number;
  isLoading: boolean;
  /** Mostra só as primeiras (Resumo). Sem limite, mostra todas (aba Demandas). */
  limite?: number;
  podeCriar: boolean;
  onNovaDemanda: () => void;
  onVerTodas?: () => void;
}

export function DemandasDoCasoCard({
  demandas,
  total,
  isLoading,
  limite,
  podeCriar,
  onNovaDemanda,
  onVerTodas,
}: DemandasDoCasoCardProps) {
  const visiveis = limite ? demandas.slice(0, limite) : demandas;

  return (
    <DetailSection title="Demandas">
      <Grid.Col span={12}>
        <Stack gap="md" w="100%">
          {isLoading ? (
            <Loader size="sm" />
          ) : visiveis.length === 0 ? (
            <Text size="sm" c="dimmed" fs="italic">
              Nenhuma demanda neste caso. Abra a primeira para iniciar o
              trabalho.
            </Text>
          ) : (
            <Stack gap="sm" w="100%">
              {visiveis.map((demanda) => (
                <Group
                  key={demanda.id}
                  justify="space-between"
                  align="center"
                  wrap="nowrap"
                  w="100%"
                >
                  <Box style={{ minWidth: 0 }}>
                    <Anchor
                      component={Link}
                      to={paths.demandas.detalhe(demanda.id)}
                      size="sm"
                      fw={600}
                      lineClamp={1}
                    >
                      {demanda.titulo}
                    </Anchor>
                    <Text size="xs" c="dimmed" mt={2}>
                      {demanda.estagiarioNome} · prazo{' '}
                      {formatarData(demanda.prazoInterno, 'somente-data')}
                    </Text>
                  </Box>

                  <Group gap={6} wrap="nowrap" style={{ flexShrink: 0 }}>
                    {demanda.tempestividade === 'FORA_DO_PRAZO' && (
                      <Badge color="red" variant="light" size="sm">
                        Fora do prazo
                      </Badge>
                    )}
                    <Badge
                      color={etapaDemandaColor[demanda.etapaAtual]}
                      variant="light"
                      size="sm"
                    >
                      {etapaDemandaLabel[demanda.etapaAtual]}
                    </Badge>
                  </Group>
                </Group>
              ))}
            </Stack>
          )}

          {(podeCriar || (limite && onVerTodas && total > limite)) && (
            <Group gap="xs">
              {podeCriar && (
                <Button variant="default" size="sm" onClick={onNovaDemanda}>
                  + Nova demanda neste caso
                </Button>
              )}
              {limite && onVerTodas && total > limite && (
                <Button variant="subtle" size="sm" onClick={onVerTodas}>
                  Ver todas ({total})
                </Button>
              )}
            </Group>
          )}
        </Stack>
      </Grid.Col>
    </DetailSection>
  );
}
