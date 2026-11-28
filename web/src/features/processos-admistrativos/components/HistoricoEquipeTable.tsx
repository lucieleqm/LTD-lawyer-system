import { Badge, Loader, Table, Text } from '@mantine/core';
import { DetailSection } from '@/components/ui/detail';
import { formatarData } from '@/utils/formatters';
import { papelCasoLabel } from '../constants';
import type { AlocacaoEquipe } from '../types';

interface HistoricoEquipeTableProps {
  alocacoes: AlocacaoEquipe[];
  isLoading: boolean;
}

export function HistoricoEquipeTable({
  alocacoes,
  isLoading,
}: HistoricoEquipeTableProps) {
  return (
    <DetailSection title="Histórico da equipe">
      {isLoading ? (
        <Loader size="sm" />
      ) : alocacoes.length === 0 ? (
        <Text size="sm" c="dimmed" fs="italic">
          Nenhum responsável foi alocado a este caso.
        </Text>
      ) : (
        <Table striped highlightOnHover withTableBorder>
          <Table.Thead>
            <Table.Tr>
              <Table.Th>Papel</Table.Th>
              <Table.Th>Responsável</Table.Th>
              <Table.Th>Início</Table.Th>
              <Table.Th>Fim</Table.Th>
              <Table.Th>Motivo da troca</Table.Th>
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {alocacoes.map((alocacao) => (
              <Table.Tr key={alocacao.id}>
                <Table.Td>{papelCasoLabel[alocacao.papel]}</Table.Td>
                <Table.Td>
                  <Text size="sm" fw={500}>
                    {alocacao.responsavel.nome}
                  </Text>
                </Table.Td>
                <Table.Td>
                  {formatarData(alocacao.criadoEm, 'somente-data')}
                </Table.Td>
                <Table.Td>
                  {alocacao.vigente ? (
                    <Badge color="green" variant="light">
                      Vigente
                    </Badge>
                  ) : (
                    formatarData(alocacao.encerradoEm, 'somente-data')
                  )}
                </Table.Td>
                <Table.Td>
                  <Text size="sm" c="dimmed">
                    {alocacao.motivoTroca ?? '-'}
                  </Text>
                </Table.Td>
              </Table.Tr>
            ))}
          </Table.Tbody>
        </Table>
      )}
    </DetailSection>
  );
}
