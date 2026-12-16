//TODO: trocar Option e FetchOptions para um arquivo separado.
export interface Option {
  value: string;
  label: string;
}

export type FetchOptions = (
  termo: string,
  page: number,
) => Promise<SliceResponse<Option>>;

export interface SliceResponse<T> {
  content: T[];
  page: number;
  size: number;
  hasNext: boolean;
}
