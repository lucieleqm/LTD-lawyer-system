import { useSearchParams } from 'react-router-dom';

/** Aba ativa guardada na URL (?aba=equipe): sobrevive a recarregar e pode ser linkada. */
export function useAbaAtiva<T extends string>(
  abasValidas: readonly T[],
  padrao: T,
) {
  const [params, setParams] = useSearchParams();
  const valor = params.get('aba');
  const aba = (abasValidas as readonly string[]).includes(valor ?? '')
    ? (valor as T)
    : padrao;

  const mudarAba = (nova: T) =>
    setParams(
      (atual) => {
        const proximo = new URLSearchParams(atual);
        proximo.set('aba', nova);
        return proximo;
      },
      { replace: true },
    );

  return [aba, mudarAba] as const;
}
