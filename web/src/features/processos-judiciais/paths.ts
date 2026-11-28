import { criarPaths } from '@/routes/paths';

export const processosJudiciaisPaths = {
  ...criarPaths('/processos-judiciais'),
} as const;
