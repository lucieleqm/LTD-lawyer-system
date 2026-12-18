import { criarPaths } from '@/routes//criarPaths';

export const processosJudiciaisPaths = {
  ...criarPaths('/processos-judiciais'),
} as const;
