import { useNavigate } from 'react-router-dom';
import { CriarProcessoAdministrativoRequest } from '../schemas/processoAdministativoschema';
import { processoAdministrativosService } from '../services/processosAdministrativosService';
import { notifications } from '@mantine/notifications';
import { paths } from '@/routes/paths';
import { Container } from '@mantine/core';
import { PageHeader } from '@/components/ui/PageHeader';
import { ProcessoAdministrativoForm } from '../components/ProcessoForm';

export default function CriarProcessoAdministrativoPage() {
  const navigate = useNavigate();

  // const opcoesPapeis = Object.entries(papelNoProcessoLabel).map(
  //   ([value, label]) => ({ value, label }),
  // );

  async function handleSalvar(dados: CriarProcessoAdministrativoRequest) {
    await processoAdministrativosService.criar(dados);
    notifications.show({
      message: 'ProcessoAdministrativo registrado com sucesso',
      color: 'teal',
    });
    navigate(paths.processosAdministrativos.lista);
  }

  return (
    <Container pos="relative">
      <PageHeader title="Novo Processo Administrativo" />

      <ProcessoAdministrativoForm modo="criar" onSubmit={handleSalvar} />
    </Container>
  );
}
