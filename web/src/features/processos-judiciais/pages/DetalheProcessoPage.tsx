import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';

import { LoadingState } from '@/components/ui/LoadingState';
import { EmptyState } from '@/components/ui/EmptyState';
import {
  DetailField,
  DetailHeader,
  DetailSection,
  DetailShell,
} from '@/components/ui/detail';
import { paths } from '@/routes/paths';
import { Table, Text } from '@mantine/core';
import { formatarData } from '@/utils/formatters';
import {
  areaDireitoLabel,
  papelNoProcessoLabel,
  processoStatusLabel,
  tribunalLabel,
} from '../constants';
import { usePermission } from '@/features/auth/hooks/usePermission';
import { EditButton } from '@/components/ui/EditButton';
import { processosJudiciaisService } from '../services/processosJudiciaisService';
import { ProcessoJudicial } from '../types';
import { AuditoriaSection } from '@/components/ui/detail/AuditoriaSection';

export default function DetalheProcessoPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [processo, setProcesso] = useState<ProcessoJudicial | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const podeEditar = usePermission('processosJudiciais:editar');

  function carregar() {
    if (!id) return;
    setIsLoading(true);
    processosJudiciaisService
      .buscarPorId(Number(id))
      .then(setProcesso)
      .finally(() => setIsLoading(false));
  }

  useEffect(carregar, [id]);

  if (isLoading) return <LoadingState />;
  if (!processo) return <EmptyState />;

  return (
    <DetailShell>
      <DetailHeader
        title={`Processo ${processo.numeroPje}`}
        breadcrumbs={[
          { label: 'Início', link: paths.home },
          { label: 'Processos Judiciais', link: paths.processos.lista },
          { label: `Processo ${processo.numeroPje}` },
        ]}
        actions={
          podeEditar && (
            <EditButton
              onClick={() => navigate(paths.processos.editar(processo.id))}
            />
          )
        }
      />

      <DetailSection title="Informações Gerais">
        <DetailField
          label="Status"
          value={processoStatusLabel[processo.status]}
        />

        <DetailField label="Número Pje" value={processo.numeroPje} />

        <DetailField
          label="Área do Direito"
          value={processo.areaDireito.nome}
        />

        <DetailField
          label="Tribunal"
          value={processo.orgaoJulgador.tribunal.nome}
        />

        <DetailField
          label="Instância"
          value={processo.orgaoJulgador.instancia}
        />

        <DetailField
          label="Órgão Julgador"
          value={processo.orgaoJulgador.nome}
        />

        <DetailField
          label="Data de Distribuição"
          value={formatarData(processo.dataDistribuicao)}
        />

        <DetailField label="Assunto" value={processo.assunto} />
      </DetailSection>

      <DetailSection title="Outras Partes Envolvidas">
        {processo.partesEnvolvidas && processo.partesEnvolvidas.length > 0 ? (
          <Table striped highlightOnHover withTableBorder>
            <Table.Thead>
              <Table.Tr>
                <Table.Th>Nome</Table.Th>
                <Table.Th>Papel no Processo</Table.Th>
                <Table.Th>Especificação</Table.Th>
              </Table.Tr>
            </Table.Thead>
            <Table.Tbody>
              {processo.partesEnvolvidas.map((parte) => (
                <Table.Tr key={parte.id}>
                  <Table.Td>
                    <Text fw={500} size="sm">
                      {parte.nome}
                    </Text>
                  </Table.Td>
                  <Table.Td>
                    <Text fw={500} size="sm">
                      {
                        papelNoProcessoLabel[
                          parte.papel as keyof typeof papelNoProcessoLabel
                        ]
                      }
                    </Text>
                  </Table.Td>
                  <Table.Td>
                    {parte.especificacaoPapel ? (
                      <Text size="sm" c="dimmed">
                        {parte.especificacaoPapel}
                      </Text>
                    ) : (
                      <Text size="sm" c="dimmed" fs="italic">
                        Não informada
                      </Text>
                    )}
                  </Table.Td>
                </Table.Tr>
              ))}
            </Table.Tbody>
          </Table>
        ) : (
          <Text c="dimmed" fs="italic" size="sm" py="sm">
            Nenhuma parte envolvida registrada neste processo.
          </Text>
        )}
      </DetailSection>

      <AuditoriaSection />
    </DetailShell>
  );
}
