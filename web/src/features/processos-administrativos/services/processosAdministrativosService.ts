import { criarCrudService } from '@/lib/api/crudService';
import {
  AlocacaoEquipe,
  AlocarRequest,
  ProcessoAdministrativo,
  ProcessoAdministrativoListResponse,
  ProcessoAdministrativoParams,
  ProcessoAdministrativoSummary,
} from '../types';
import {
  AtualizarProcessoAdministrativoRequest,
  CriarProcessoAdministrativoRequest,
} from '../schemas/processoAdministativoschema';
import { api } from '@/lib/api/axios';
import { MotivoEncerramento } from '../constants';
import { Option, SliceResponse } from '@/types/sliceResponse';

type ProcessoAdministrativoCrud = {
  listItem: ProcessoAdministrativoListResponse;
  detail: ProcessoAdministrativo;
  create: CriarProcessoAdministrativoRequest;
  update: AtualizarProcessoAdministrativoRequest;
  params: ProcessoAdministrativoParams;
};

const baseService = criarCrudService<ProcessoAdministrativoCrud>({
  baseUrl: '/processos-administrativos',
});

export const processoAdministrativosService = {
  ...baseService,

  listarAlocacoes: async (id: number): Promise<AlocacaoEquipe[]> => {
    const { data } = await api.get(`processos-administrativos/${id}/alocacoes`);
    return data;
  },

  alocar: async (
    id: number,
    request: AlocarRequest,
  ): Promise<AlocacaoEquipe> => {
    const { data } = await api.post(
      `processos-administrativos/${id}/alocacoes`,
      request,
    );
    return data;
  },

  iniciarAndamento: async (id: number): Promise<void> => {
    await api.patch(`processos-administrativos/${id}/iniciar-andamento`);
  },

  encerrar: async (
    id: number,
    request: { motivo: MotivoEncerramento; observacao?: string },
  ): Promise<void> => {
    await api.patch(`processos-administrativos/${id}/encerrar`, request);
  },

  listarOpcoes: async (termo?: string): Promise<SliceResponse<Option>> => {
    const { data } = await api.get<
      SliceResponse<ProcessoAdministrativoSummary>
    >('processosAdministrativos/opcoes', {
      params: { busca: termo || undefined },
    });

    return {
      ...data,
      content: data.content.map((processo) => ({
        value: String(processo.id),
        label: `${processo.numero} · ${processo.assistidoNome}`,
      })),
    };
  },
};
