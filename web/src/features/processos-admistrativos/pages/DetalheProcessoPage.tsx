import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';

import { LoadingState } from '@/components/ui/LoadingState';
import { EmptyState } from '@/components/ui/EmptyState';
import {
  DetailField,
  DetailHeader,
  DetailSection,
  DetailShell,
} from '@/components/ui/detail';
import { paths } from '@/routes/paths';
import {
  Anchor,
  Box,
  Button,
  Grid,
  Spoiler,
  Stack,
  Table,
  Tabs,
  Text,
} from '@mantine/core';
import { formatarData } from '@/utils/formatters';

import { usePermission } from '@/features/auth/hooks/usePermission';
import { EditButton } from '@/components/ui/EditButton';
import {
  statusProcessoAdministrativoColor,
  statusProcessoAdministrativoLabel,
} from '../constants';
import { PapelCaso, ProcessoAdministrativo } from '../types';
import { processoAdministrativosService } from '../services/processosAdministrativosService';
import { AuditoriaSection } from '@/components/ui/detail/AuditoriaSection';
import { useAbaAtiva } from '@/hooks/useAbaAtiva';
import { useAsyncData } from '@/hooks/useAsyncData';
import { demandasService } from '@/features/demandas/services/demandasService';
import { processosJudiciaisService } from '@/features/processos-judiciais/services/processosJudiciaisService';
import { ResumoCaso } from '../components/ResumoDoCaso';
import { EquipeDoCasoCard } from '../components/EquipeDoCasoCard';
import { AlocarResponsavelDrawer } from '../components/AlocarResponsavelDrawer';
import { HistoricoEquipeTable } from '../components/HistoricoEquipeTable';
import { AcoesDoCaso } from '../components/AcoesDoCaso';
import { ProcessosJudiciaisDoCasoCard } from '../components/ProcessosJudiciaisDoCasoCard';

const ABAS = ['resumo', 'demandas', 'processos-judiciais', 'equipe'] as const;

export default function DetalheProcessoAdministrativoPage() {
  const { id } = useParams<{ id: string }>();
  const processoId = Number(id);

  const navigate = useNavigate();

  const [aba, mudarAba] = useAbaAtiva(ABAS, 'resumo');
  const [papelEmEdicao, setPapelEmEdicao] = useState<PapelCaso | null>(null);

  const podeCriarDemanda = usePermission('demandas:criar');
  const podeAlocar = usePermission('processosAdmnistrativos:alocar');

  const podeEditar = usePermission('processosAdministrativos:editar');
  const podeEncerrarProcessoAdministrativo = usePermission(
    'processosAdministrativos:encerrar',
  );

  const {
    data: processo,
    isLoading,
    recarregar,
  } = useAsyncData(
    () => processoAdministrativosService.buscarPorId(processoId),
    [processoId],
  );

  // const demandas = useAsyncData(
  //   () =>
  //     demandasService.listar({
  //       processoAdministrativoId: processoId,
  //       size: 50,
  //     }),
  //   [processoId],
  // );

  const processosJudiciais = useAsyncData(
    () =>
      processosJudiciaisService.listar({
        processoAdministrativoId: processoId,
      }),
    [processoId],
  );

  const alocacoes = useAsyncData(
    () => processoAdministrativosService.listarAlocacoes(processoId),
    [processoId],
    aba === 'equipe',
  );

  // function carregar() {
  //   if (!id) return;
  //   setIsLoading(true);
  //   processoAdministrativosService
  //     .buscarPorId(Number(id))
  //     .then(setProcesso)
  //     .finally(() => setIsLoading(false));
  // }

  // useEffect(carregar, [id]);

  if (isLoading && !processo) return <LoadingState />;
  if (!processo) return <EmptyState />;

  const encerrado = processo.status === 'ENCERRADO';
  // const listaDemandas = demandas.data?.content ?? [];
  // const totalDemandas = demandas.data?.totalElements ?? 0;

  // function irParaNovaDemanda(processoJudicialId?: number) {
  //   navigate(
  //     paths.demandas.novoDoCaso({
  //       processoAdministrativoId: processoId,
  //       processoJudicialId,
  //     }),
  //   );
  // }

  function aoAlterarEquipe() {
    recarregar(); // cartão da equipe e botão "Iniciar andamento"
    alocacoes.recarregar();
    // demandas.recarregar(); // a troca pode ter levado demandas em aberto para o novo responsável
  }

  return (
    <DetailShell>
      <DetailHeader
        title={`${processo.titulo}`}
        description={
          <>
            Assistido(a):{' '}
            <Anchor
              component={Link}
              to={paths.assistidos.detalhe(processo.assistido.id)}
            >
              {processo.assistido.nome}
            </Anchor>{' '}
            · Área: {processo.areaDireito.nome} · Aberto em{' '}
            {formatarData(processo.criadoEm, 'somente-data')}
          </>
        }
        breadcrumbs={[
          { label: 'Início', link: paths.home },
          {
            label: 'Processos Administrativos',
            link: paths.processosAdministrativos.lista,
          },
          { label: `${processo.numero}` },
        ]}
        badges={[
          {
            label: statusProcessoAdministrativoLabel[processo.status],
            color: statusProcessoAdministrativoColor[processo.status],
            variant: 'light',
          },
        ]}
        actions={<AcoesDoCaso processo={processo} onAtualizado={recarregar} />}
      />
      <Tabs
        value={aba}
        onChange={(valor) => valor && mudarAba(valor as (typeof ABAS)[number])}
      >
        <Tabs.List>
          <Tabs.Tab value="resumo">Resumo</Tabs.Tab>
          <Tabs.Tab value="demandas">
            Demandas{/*{demandas.data ? ` (${totalDemandas})` : ''}*/}
          </Tabs.Tab>
          <Tabs.Tab value="processos-judiciais">
            Processos judiciais
            {/*{processosJudiciais.data
              ? ` (${processosJudiciais.data.length})`
              : ''}*/}
          </Tabs.Tab>
          <Tabs.Tab value="equipe">Equipe</Tabs.Tab>
        </Tabs.List>

        <Tabs.Panel value="resumo" pt="md">
          <Grid>
            <Grid.Col span={{ base: 12, md: 8 }}>
              <Stack>
                <ResumoCaso processo={processo} />
                <EquipeDoCasoCard
                  equipe={processo.equipe}
                  podeAlocar={podeAlocar && !encerrado}
                  onAlocar={setPapelEmEdicao}
                  onVerHistorico={() => mudarAba('equipe')}
                />
                {/* <DemandasDoCasoCard
                  demandas={listaDemandas}
                  total={totalDemandas}
                  isLoading={demandas.isLoading}
                  limite={5}
                  podeCriar={podeCriarDemanda && !encerrado}
                  onNovaDemanda={() => irParaNovaDemanda()}
                  onVerTodas={() => mudarAba('demandas')}
                /> */}
              </Stack>
            </Grid.Col>
            <Grid.Col span={{ base: 12, md: 4 }}>
              <Stack>
                {/*
                <ProcessosJudiciaisDoCasoCard
                  processos={processosJudiciais.data ?? []}
                  isLoading={processosJudiciais.isLoading}
                  podeCriarDemanda={podeCriarDemanda && !encerrado}
                  onNovaDemanda={irParaNovaDemanda}
                />
                */}
                <AuditoriaSection dados={processo} />
              </Stack>
            </Grid.Col>
          </Grid>
        </Tabs.Panel>

        <Tabs.Panel value="equipe" pt="md">
          <Stack>
            <EquipeDoCasoCard
              equipe={processo.equipe}
              podeAlocar={podeAlocar && !encerrado}
              onAlocar={setPapelEmEdicao}
            />
            <HistoricoEquipeTable
              alocacoes={alocacoes.data ?? []}
              isLoading={alocacoes.isLoading}
            />
          </Stack>
        </Tabs.Panel>
      </Tabs>

      {papelEmEdicao && (
        <AlocarResponsavelDrawer
          opened
          onClose={() => setPapelEmEdicao(null)}
          processoId={processoId}
          papel={papelEmEdicao}
          atual={
            papelEmEdicao === 'PROFESSOR'
              ? processo.equipe.professor
              : processo.equipe.advogado
          }
          onSucesso={aoAlterarEquipe}
        />
      )}
    </DetailShell>
  );
}
