import { criarPaths } from '@/routes/criarPaths';

export const assistidosPaths = {
  ...criarPaths('/assistidos'),
} as const;
