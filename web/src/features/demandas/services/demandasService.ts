import { api } from '@/lib/api/axios';

import {
  AcaoDisponivel,
  Demanda,
  DemandaFiltro,
  DemandaRequest,
  Tramitacao,
  DemandaUpdateRequest,
  ProtocoloRequest,
  ResponsaveisRequest,
  TramitarRequest,
  DemandaListItem,
} from '../types';
import { PageResponse } from '@/types/pageResponse';
import { criarCrudService } from '@/lib/api/crudService';

const BASE_URL = '/demandas';

type Paginacao = { page?: number; size?: number; sort?: string };

interface DemandaCrudTypes {
  listItem: DemandaListItem;
  detail: Demanda;
  create: DemandaRequest;
  update: DemandaUpdateRequest;
  params: DemandaFiltro;
}

const baseDemandasService = criarCrudService<DemandaCrudTypes>({
  baseUrl: BASE_URL,
});

export const demandasService = {
  ...baseDemandasService,

  /** Troca pontual de responsáveis. Informe só quem muda. */
  reatribuir: async (id: number, request: ResponsaveisRequest): Promise<Demanda> => {
    const { data } = await api.patch(`${BASE_URL}/${id}/responsaveis`, request);
    return data;
  },

  // ---- fluxo ----

  listarAcoesDisponiveis: async (id: number): Promise<AcaoDisponivel[]> => {
    const { data } = await api.get(`${BASE_URL}/${id}/tramitacoes/disponiveis`);
    return data;
  },

  tramitar: async (id: number, request: TramitarRequest): Promise<Tramitacao> => {
    const { data } = await api.post(`${BASE_URL}/${id}/tramitacoes`, request);
    return data;
  },

  listarTramitacoes: async (id: number, paginacao: Paginacao = {}): Promise<PageResponse<Tramitacao>> => {
    const { data } = await api.get(`${BASE_URL}/${id}/tramitacoes`, {
      params: paginacao,
    });
    return data;
  },

  /** Cria o processo judicial quando a demanda ainda não tem um (primeira petição). */
  protocolar: async (id: number, request: ProtocoloRequest): Promise<Demanda> => {
    const { data } = await api.post(`${BASE_URL}/${id}/protocolo`, request);
    return data;
  },
};
