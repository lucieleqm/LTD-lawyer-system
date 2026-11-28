import { api } from '@/lib/api/axios';
import { StatusProcessoJudicial } from '../enums';
import { CriarProcessoRequest } from '../schema';
import {
  ProcessoJudicial,
  ProcessoJudicialFiltro,
  ProcessoListItem,
} from '../types';
import { criarCrudService } from '@/lib/api/crudService';

const BASE = 'processos-judiciais';

type ProcessoJudicialCrud = {
  item: ProcessoListItem;
  detail: ProcessoJudicial;
  create: CriarProcessoRequest;
  update: CriarProcessoRequest;
  params: ProcessoJudicialFiltro;
};

const baseService = criarCrudService<ProcessoJudicialCrud>({
  baseUrl: BASE,
});

export const processosJudiciaisService = {
  ...baseService,

  alterarStatus: async (
    id: number,
    status: StatusProcessoJudicial,
  ): Promise<ProcessoJudicial> => {
    const { data } = await api.patch(`${BASE}/${id}/status`, { status });
    return data;
  },
};

// export const processosService = {
//   listar: async ({
//     pageIndex,
//     pageSize,
//     termo,
//     areaDireito,
//     tribunal,
//     status,
//     sort,
//   }: ListarProcessosParams): Promise<PageResponse<ProcessoListItem>> => {
//     const { data } = await api.get('/processos', {
//       params: {
//         page: pageIndex,
//         size: pageSize,
//         termo: termo,
//         areaDireito: areaDireito,
//         tribunal: tribunal,
//         status: status,
//         sort: sort,
//       },
//     });
//     return data;
//   },

//   buscarPorId: async (id: number): Promise<Processo> => {
//     const { data } = await api.get(`/processos/${id}`);
//     return data;
//   },

//   criar: async (dados: CriarProcessoRequest): Promise<Processo> => {
//     const { data } = await api.post('/processos', dados);
//     return data;
//   },

//   atualizar: async (
//     id: number,
//     dados: AtualizarProcessoRequest,
//   ): Promise<Processo> => {
//     const { data } = await api.put(`/processos/${id}`, dados);
//     return data;
//   },
// };
