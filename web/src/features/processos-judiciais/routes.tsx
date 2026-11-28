import { RouteObject } from 'react-router-dom';
import { paths } from '@/routes/paths';

import { RoleGuard } from '@/routes/RoleGuard';
import CriarProcessoPage from './pages/CriarProcessoPage';
import ListaProcessosPage from './pages/ListaProcessosPage';
import DetalheProcessoPage from './pages/DetalheProcessoPage';
import EditarProcessoPage from './pages/EditarProcessoPage';

export const processosJudiciaisRoutes: RouteObject[] = [
  {
    path: paths.processosJudiciais.lista,
    element: (
      <RoleGuard action="processosJudiciais:visualizar">
        <ListaProcessosPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosJudiciais.detalhe(':id'),
    element: (
      <RoleGuard action="processosJudiciais:visualizar">
        <DetalheProcessoPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosJudiciais.novo,
    element: (
      <RoleGuard action="processosJudiciais:criar">
        <CriarProcessoPage />
      </RoleGuard>
    ),
  },
  {
    path: paths.processosJudiciais.editar(':id'),
    element: (
      <RoleGuard action="processosJudiciais:editar">
        <EditarProcessoPage />
      </RoleGuard>
    ),
  },
];
