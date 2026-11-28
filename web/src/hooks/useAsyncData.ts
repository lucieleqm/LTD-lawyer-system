import { useCallback, useEffect, useState } from 'react';

/**
 * Carrega dados assíncronos com estado de loading e recarga manual.
 * - `habilitado`: adia a busca (ex.: só carregar quando a aba for aberta).
 * - Durante uma recarga, `data` mantém o valor anterior; use `isLoading && !data`
 *   para mostrar o loading apenas na primeira carga.
 */
export function useAsyncData<T>(
  carregar: () => Promise<T>,
  deps: ReadonlyArray<unknown>,
  habilitado = true,
) {
  const [data, setData] = useState<T | null>(null);
  const [isLoading, setIsLoading] = useState(habilitado);
  const [versao, setVersao] = useState(0);

  useEffect(() => {
    if (!habilitado) return;
    let ativo = true;
    setIsLoading(true);
    carregar()
      .then((resultado) => ativo && setData(resultado))
      .catch(() => ativo && setData(null))
      .finally(() => ativo && setIsLoading(false));
    return () => {
      ativo = false; // descarta resposta de uma busca já substituída
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, versao, habilitado]);

  const recarregar = useCallback(() => setVersao((v) => v + 1), []);

  return { data, isLoading, recarregar };
}
