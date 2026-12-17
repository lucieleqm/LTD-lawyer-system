import { PageResponse } from './pageResponse';
import { SliceResponse } from './sliceResponse';
import { BaseResponse as Auditoria } from './baseResponse';

export type { PageResponse, SliceResponse, Auditoria };

export type EntityId = number | string;

export interface BaseListParams {
  pageIndex?: number;
  pageSize?: number;
  sort?: string | string[];
  search?: string;
}
