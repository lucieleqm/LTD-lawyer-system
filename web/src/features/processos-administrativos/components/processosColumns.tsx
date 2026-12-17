import { getTableHelpers } from '@/components/ui/dataTable/columnHelpers';
import { Role } from '@/constants/roles';
import { filtrarColunasPorRole } from '@/features/demandas/columnVisibility';
import { ProcessoAdministrativoListResponse } from '../types';
import { statusProcessoAdministrativoLabel } from '../constants';

interface ColunasCallbacks {
  onEditar: (id: string | number) => void;
  onVerDetalhe: (id: string | number) => void;
  podeEditar: boolean;
  role: Role;
}

export function getProcessosColumns({
  onEditar,
  onVerDetalhe,
  podeEditar,
  role,
}: ColunasCallbacks) {
  const helpers = getTableHelpers<ProcessoAdministrativoListResponse>();

  const colunas = [
    // helpers.selection({ size: 20 }),
    helpers.link(
      'numero',
      'Número do Processo',
      (row) => onVerDetalhe(row.id),
      {
        enableSorting: false,
      },
    ),

    helpers.text('titulo', 'Título', { enableSorting: false }),
    helpers.enumMap('status', 'Status', statusProcessoAdministrativoLabel, {
      enableSorting: false,
    }),
    helpers.text('areaDireitoNome', 'Área do Direito', {
      enableSorting: false,
    }),
    helpers.text('assistidoNome', 'Assistido', { enableSorting: false }),
    helpers.date('criadoEm', 'Data de Criação'),

    ...helpers.edit(onEditar, podeEditar),
  ];

  return filtrarColunasPorRole(colunas, role);
}
