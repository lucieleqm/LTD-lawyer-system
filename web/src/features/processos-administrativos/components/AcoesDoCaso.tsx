import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@mantine/core';
import { useDisclosure } from '@mantine/hooks';
import { notifications } from '@mantine/notifications';

import { usePermission } from '@/features/auth/hooks/usePermission';
import { paths } from '@/routes/paths';


import { processoAdministrativosService } from '../services/processosAdministrativosService';
import type { ProcessoAdministrativo } from '../types';
import { EncerrarCasoModal } from './EncerrarCasoModal';

interface AcoesDoCasoProps {
  processo: ProcessoAdministrativo;
  onAtualizado: () => void;
}

/** Botões do cabeçalho. Cada um aparece só quando a regra do back permitiria a ação. */
export function AcoesDoCaso({ processo, onAtualizado }: AcoesDoCasoProps) {
  const navigate = useNavigate();
  const [modalAberto, { open, close }] = useDisclosure(false);
  const [iniciando, setIniciando] = useState(false);

  const podeEditar = usePermission('processosAdministrativos:editar');
  const podeEncerrar = usePermission('processosAdministrativos:encerrar');
  const podeCriarDemanda = usePermission('demandas:criar');

  // Encerrado não aceita novas demandas nem alterações (o back recusa vínculo com caso encerrado)
  if (processo.status === 'ENCERRADO') return null;

  // O caso só entra em andamento com professor responsável alocado
  const podeIniciar =
    podeEditar &&
    processo.status === 'ABERTO' &&
    processo.equipe.professor !== null;

  async function iniciarAndamento() {
    setIniciando(true);
    try {
      await processoAdministrativosService.iniciarAndamento(processo.id);
      notifications.show({ color: 'green', message: 'Caso em andamento' });
      onAtualizado();
    } catch (erro) {
      notifications.show({
        color: 'red',
        title: 'Não foi possível iniciar',
        message: "detalheDoErro(erro",
      });
    } finally {
      setIniciando(false);
    }
  }

  return (
    <>
      {podeIniciar && (
        <Button variant="light" loading={iniciando} onClick={iniciarAndamento}>
          Iniciar andamento
        </Button>
      )}
      {podeEncerrar && (
        <Button variant="outline" onClick={open}>
          Encerrar caso
        </Button>
      )}
      {/* {podeCriarDemanda && (
        <Button
          onClick={() =>
            navigate(
              paths.demandas.novoDoCaso({
                processoAdministrativoId: processo.id,
              }),
            )
          }
        >
          + Nova demanda
        </Button>
      )} */}

      <EncerrarCasoModal
        opened={modalAberto}
        onClose={close}
        processoId={processo.id}
        onSucesso={onAtualizado}
      />
    </>
  );
}
