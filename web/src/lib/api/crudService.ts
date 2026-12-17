import { api } from '@/lib/api/axios';
import { BaseListParams, EntityId } from '@/types/api';
import { PageResponse } from '@/types/pageResponse';
import { SliceResponse } from '@/types/sliceResponse';

interface CrudTypes {
  listItem?: unknown;
  summary?: unknown;
  detail?: unknown;
  create?: unknown;
  update?: unknown;
  params?: BaseListParams;
}

export type DefineCrud<
  T extends CrudTypes & Record<Exclude<keyof T, keyof CrudTypes>, never>,
> = T;

type ResolveParams<T extends CrudTypes> = T['params'] extends BaseListParams
  ? T['params']
  : BaseListParams;

interface CrudServiceConfig<T extends CrudTypes> {
  baseUrl: string;
  mapListParams?: (params: ResolveParams<T>) => Record<string, unknown>;
}

function cleanParams(params: Record<string, unknown>): Record<string, unknown> {
  const cleaned: Record<string, unknown> = {};

  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null) continue;

    if (typeof value === 'string') {
      const trimmed = value.trim();
      if (trimmed !== '') cleaned[key] = trimmed;
      continue;
    }

    if (Array.isArray(value)) {
      if (value.length > 0) cleaned[key] = value;
      continue;
    }

    cleaned[key] = value;
  }

  return cleaned;
}

export function criarCrudService<
  T extends CrudTypes & Record<Exclude<keyof T, keyof CrudTypes>, never>,
>({ baseUrl, mapListParams }: CrudServiceConfig<T>) {
  function buildQueryParams(params: ResolveParams<T>) {
    const { pageIndex = 0, pageSize = 15, sort, search, ...rest } = params;
    const extraParams = mapListParams ? mapListParams(params) : rest;

    return cleanParams({
      page: pageIndex,
      size: pageSize,
      sort,
      termo: search,
      ...extraParams,
    });
  }
  return {
    listar: async (
      params: ResolveParams<T> = {} as ResolveParams<T>,
    ): Promise<PageResponse<T['listItem']>> => {
      const { data } = await api.get(baseUrl, {
        params: buildQueryParams(params),
      });
      return data;
    },

    listarOpcoes: async (
      params: ResolveParams<T> = {} as ResolveParams<T>,
    ): Promise<SliceResponse<T['summary']>> => {
      const { data } = await api.get<SliceResponse<T['summary']>>(
        `${baseUrl}/opcoes`,
        {
          params: buildQueryParams(params),
        },
      );
      return data;
    },

    buscarPorId: async (id: EntityId): Promise<T['detail']> => {
      const { data } = await api.get(`${baseUrl}/${id}`);
      return data;
    },

    criar: async (payload: T['create']): Promise<T['detail']> => {
      const { data } = await api.post(baseUrl, payload);
      return data;
    },

    editar: async (id: EntityId, dados: T['update']): Promise<T['detail']> => {
      const { data } = await api.put(`${baseUrl}/${id}`, dados);
      return data;
    },

    deletar: async (id: EntityId): Promise<void> => {
      await api.delete(`${baseUrl}/${id}`);
    },
  };
}
