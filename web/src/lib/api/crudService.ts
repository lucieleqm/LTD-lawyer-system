import { api } from '@/lib/api/axios';
import { PageResponse } from '@/types/pageResponse';

export interface BaseListParams {
  pageIndex?: number;
  pageSize?: number;
  sort?: string;
}

export interface CrudTipos<
  TItemList = unknown,
  TDetail = unknown,
  TCreate = unknown,
  TUpdate = TCreate,
  TParams extends BaseListParams = BaseListParams,
> {
  item: TItemList;
  detail: TDetail;
  create: TCreate;
  update: TUpdate;
  params: TParams;
}

interface CrudServiceConfig<T extends CrudTipos> {
  baseUrl: string;
  mapListParams?: (params: T['params']) => Record<string, unknown>;
}

export function criarCrudService<T extends CrudTipos>({
  baseUrl,
  mapListParams,
}: CrudServiceConfig<T>) {
  return {
    listar: async ({
      pageIndex = 0,
      pageSize = 15,
      sort,
      ...rest
    }: T['params']): Promise<PageResponse<T['item']>> => {
      const extraParams = mapListParams
        ? mapListParams({ pageIndex, pageSize, sort, ...rest } as T['params'])
        : rest;

      const { data } = await api.get(baseUrl, {
        params: {
          page: pageIndex,
          size: pageSize,
          ...(sort ? { sort } : {}),
          ...extraParams,
        },
      });
      return data;
    },

    buscarPorId: async (id: number): Promise<T['detail']> => {
      const { data } = await api.get(`${baseUrl}/${id}`);
      return data;
    },

    criar: async (dados: T['create']): Promise<T['detail']> => {
      const { data } = await api.post(baseUrl, dados);
      return data;
    },

    atualizar: async (id: number, dados: T['update']): Promise<T['detail']> => {
      const { data } = await api.put(`${baseUrl}/${id}`, dados);
      return data;
    },
  };
}
