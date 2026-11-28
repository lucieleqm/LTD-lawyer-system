import { Anchor, Button, Group, Loader, Stack, Text } from '@mantine/core';
import { Link } from 'react-router-dom';
import { DetailSection } from '@/components/ui/detail';
import type { ProcessoJudicialSummary } from '@/features/processos-judiciais/types';
import { paths } from '@/routes/paths';

interface ProcessosJudiciaisDoCasoCardProps {
  processos: ProcessoJudicialSummary[];
  isLoading: boolean;
  podeCriarDemanda: boolean;
  onNovaDemanda: (processoJudicialId: number) => void;
}

export function ProcessosJudiciaisDoCasoCard({
  processos,
  isLoading,
  podeCriarDemanda,
  onNovaDemanda,
}: ProcessosJudiciaisDoCasoCardProps) {
  return (
    <DetailSection title="Processos judiciais">
      {isLoading ? (
        <Loader size="sm" />
      ) : processos.length === 0 ? (
        <Text size="sm" c="dimmed" fs="italic">
          Nenhum processo judicial ainda. Ele é criado ao protocolar uma petição
          inicial.
        </Text>
      ) : (
        <Stack gap="sm">
          {processos.map((processo) => (
            <Group key={processo.id} justify="space-between" wrap="nowrap">
              <div>
                <Anchor
                  component={Link}
                  to={paths.processosJudiciais.detalhe(processo.id)}
                  size="sm"
                  fw={600}
                >
                  {processo.numeroPje}
                </Anchor>
                <Text size="xs" c="dimmed">
                  {processo.orgaoJulgadorNome}
                </Text>
              </div>
              {podeCriarDemanda && (
                <Button
                  variant="default"
                  onClick={() => onNovaDemanda(processo.id)}
                >
                  Nova demanda neste processo
                </Button>
              )}
            </Group>
          ))}
          <Text size="xs" c="dimmed">
            Petições de impulso, recursos e manifestações já saem vinculadas ao
            processo escolhido.
          </Text>
        </Stack>
      )}
    </DetailSection>
  );
}
