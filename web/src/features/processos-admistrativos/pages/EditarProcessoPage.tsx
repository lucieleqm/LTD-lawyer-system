import { useNavigate, useParams } from 'react-router-dom';
import { ProcessoAdministrativo } from '../types';
import { useEffect, useState } from 'react';

import { AtualizarProcessoAdministrativoRequest } from '../schemas/processoAdministativoschema';
import { notifications } from '@mantine/notifications';
import { paths } from '@/routes/paths';
import { EmptyState } from '@/components/ui/EmptyState';
import { PageHeader } from '@/components/ui/PageHeader';
import { LoadingState } from '@/components/ui/LoadingState';
import { processoAdministrativosService } from '../services/processosAdministrativosService';
import { ProcessoAdministrativoForm } from '../components/ProcessoForm';

function paraValoresDoForm(processo: ProcessoAdministrativo) {
  return {
    areaDireitoId: processo.areaDireito.id,
    titulo: processo.titulo,
    descricao: processo.descricao,
    assistidoId: processo.assistido.id,
  };
}

export default function EditarProcessoAdministrativoPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [processo, setProcesso] = useState<ProcessoAdministrativo | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!id) return;

    processoAdministrativosService
      .buscarPorId(Number(id))
      .then(setProcesso)
      .finally(() => setIsLoading(false));
  }, [id]);

  async function handleSalvar(dados: AtualizarProcessoAdministrativoRequest) {
    await processoAdministrativosService.atualizar(Number(id), dados);
    notifications.show({
      message: 'Processo atualizado com sucesso',
      color: 'teal',
    });
    navigate(paths.processosAdministrativos.lista);
  }

  if (isLoading) {
    return <LoadingState />;
  }

  if (!processo) {
    return <EmptyState message="Processo não encontrado." />;
  }

  return (
    <div>
      <PageHeader title={`Editar Processo ${processo.numero}`} />
      <ProcessoAdministrativoForm
        modo="editar"
        valoresIniciais={paraValoresDoForm(processo)}
        onSubmit={handleSalvar}
      />
    </div>
  );
}
