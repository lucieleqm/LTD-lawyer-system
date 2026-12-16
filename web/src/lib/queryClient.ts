import { QueryClient } from '@tanstack/react-query';
import { isAxiosError } from 'axios';

export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000 * 60 * 2, // 2 minutos sem refazer fetch desnecessário
      gcTime: 1000 * 60 * 10, // 10 minutos em memória após desmontar
      retry: (failureCount, error) => {
        if (
          isAxiosError(error) &&
          [401, 403, 404].includes(error.response?.status ?? 0)
        ) {
          return false;
        }
        return failureCount < 1;
      },
      refetchOnWindowFocus: false,
    },
    mutations: {
      retry: 0,
    },
  },
});
