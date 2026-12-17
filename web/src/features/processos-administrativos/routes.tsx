import { RouteObject } from 'react-router-dom';
import { paths } from '@/routes/paths';

import { RoleGuard } from '@/routes/RoleGuard';
import CriarProcessoAdministrativoPage from './pages/CriarProcessoPage';
import ListaProcessosAdministrativosPage from './pages/ListaProcessosPage';
import DetalheProcessoAdministrativoPage from './pages/DetalheProcessoPage';
import EditarProcessoAdministrativoPage from './pages/EditarProcessoPage';

export const processosAdministrativosRoutes: RouteObject[] = [
  {
    path: paths.processosAdministrativos.lista,
    element: (
      <RoleGuard action="processosAdministrativos:visualizar">
        <ListaProcessosAdministrativosPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosAdministrativos.detalhe(':id'),
    element: (
      <RoleGuard action="processosAdministrativos:visualizar">
        <DetalheProcessoAdministrativoPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosAdministrativos.novo,
    element: (
      <RoleGuard action="processosAdministrativos:criar">
        <CriarProcessoAdministrativoPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosAdministrativos.editar(':id'),
    element: (
      <RoleGuard action="processosAdministrativos:editar">
        <EditarProcessoAdministrativoPage />
      </RoleGuard>
    ),
  },
];
