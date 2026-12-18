import { criarPaths } from '@/routes/criarPaths';

export const processosAdministrativosPaths = {
  ...criarPaths('/processos-administrativos'),
} as const;
