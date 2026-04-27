import { useQuery, keepPreviousData, useSuspenseQuery } from "@tanstack/react-query";
import { cultosApi } from "../api/cultosApi";

export function useCultos(page = 0, size = 10, query = "") {
  return useQuery({
    queryKey: ["cultos", { page, size, query }],
    queryFn: () => {
      if (query && query.trim().length > 0) {
        return cultosApi.search(query, page, size);
      }
      return cultosApi.getAll(page, size);
    },
    placeholderData: keepPreviousData,
  });
}

export function useCulto(id: string) {
  return useSuspenseQuery({
    queryKey: ["cultos", id],
    queryFn: () => cultosApi.getById(id),
  });
}

export function useSearchCultos(query: string, page = 0, size = 10) {
  return useSuspenseQuery({
    queryKey: ["cultos", "search", { query, page, size }],
    queryFn: () => cultosApi.search(query, page, size),
  });
}
