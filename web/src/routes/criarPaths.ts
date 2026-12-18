export type IdParam = string | number;

/**
 * Gera o conjunto padrão de caminhos de um módulo.
 * Use em cada feature para montar as URLs de navegação e estenda se houver telas extras.
 *
 * @param basePath Caminho base da rota no frontend (ex.: `'/processos-administrativos'`).
 */
export function criarPaths(basePath: string) {
  const cleanBase = basePath.replace(/\/+$/, '');

  return {
    lista: cleanBase,
    detalhe: (id: IdParam) => `${cleanBase}/${id}`,
    novo: `${cleanBase}/novo`,
    editar: (id: IdParam) => `${cleanBase}/${id}/editar`,
  } as const;
}
