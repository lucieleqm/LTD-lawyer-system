import { useInfiniteQuery } from '@tanstack/react-query';
import { SliceResponse } from '@/types/sliceResponse';

interface UseOpcoesInfinitasParams<
  TItem,
  TFilters extends Record<string, unknown>,
> {
  queryKey: readonly unknown[];
  queryFn: (
    params: { pageIndex: number; pageSize: number } & TFilters,
  ) => Promise<SliceResponse<TItem>>;
  filters?: TFilters;
  pageSize?: number;
  enabled?: boolean;
}

export function useOpcoesInfinitas<
  TItem,
  TFilters extends Record<string, unknown> = Record<string, never>,
>({
  queryKey,
  queryFn,
  filters = {} as TFilters,
  pageSize = 20,
  enabled = true,
}: UseOpcoesInfinitasParams<TItem, TFilters>) {
  const query = useInfiniteQuery({
    queryKey: [...queryKey, 'opcoes-infinitas', filters],
    initialPageParam: 0,
    enabled,
    queryFn: ({ pageParam }) =>
      queryFn({
        pageIndex: pageParam,
        pageSize,
        ...filters,
      }),
    getNextPageParam: (lastPage) =>
      lastPage.hasNext ? lastPage.page + 1 : undefined,
  });

  const opcoes = query.data?.pages.flatMap((page) => page.content) ?? [];

  return {
    ...query,
    opcoes,
  };
}
