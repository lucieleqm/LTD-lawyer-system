import { criarPaths } from '@/routes/paths';

export const processosAdministrativosPaths = {
  ...criarPaths('/processos-administrativos'),
} as const;
