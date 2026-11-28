import { criarPaths } from '@/routes/paths';

export const assistidosPaths = {
  ...criarPaths('/assistidos'),
} as const;
