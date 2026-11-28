import { useNavigate } from 'react-router-dom';
import { CriarProcessoRequest } from '../schema';

import { notifications } from '@mantine/notifications';
import { paths } from '@/routes/paths';
import { Container } from '@mantine/core';
import { PageHeader } from '@/components/ui/PageHeader';

import { papelNoProcessoLabel } from '../constants';
import { processosJudiciaisService } from '../services/processosJudiciaisService';
import { ProcessoJudicialForm } from '../components/ProcessoForm';

export default function CriarProcessoPage() {
  const navigate = useNavigate();

  const opcoesPapeis = Object.entries(papelNoProcessoLabel).map(
    ([value, label]) => ({ value, label }),
  );

  async function handleSalvar(dados: CriarProcessoRequest) {
    await processosJudiciaisService.criar(dados);
    notifications.show({
      message: 'Processo registrado com sucesso',
      color: 'teal',
    });
    navigate(paths.processos.lista);
  }

  return (
    <Container pos="relative">
      <PageHeader title="Novo Processo Judicial" />

      <ProcessoJudicialForm
        modo="criar"
        onSubmit={handleSalvar}
        opcoesPapeis={opcoesPapeis}
      />
    </Container>
  );
}
