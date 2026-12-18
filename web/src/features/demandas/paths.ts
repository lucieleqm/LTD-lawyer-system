import { criarPaths, type IdParam } from '@/routes/criarPaths';

export interface NovaDemandaDoCasoContexto {
  processoAdministrativoId: IdParam;
  processoJudicialId?: IdParam;
  movimentacaoOrigemId?: IdParam;
}

const base = criarPaths('/demandas');

export const demandasPaths = {
  ...base,
  novoDoCaso: (contexto: NovaDemandaDoCasoContexto) => {
    const params = new URLSearchParams();

    Object.entries(contexto).forEach(([key, value]) => {
      if (value != null && value !== '') {
        params.set(key, String(value));
      }
    });

    return `${base.novo}?${params.toString()}`;
  },
} as const;
