import { BaseResponse } from '@/types/baseResponse';
import { OrgaoJulgador } from '../orgaos-julgadores/types';
import { ProcessoStatus, Tribunal } from './constants';
import { AreaDireito } from '../areas-direito/types';

export interface ParteEnvolvida {
  id: number;
  nome: string;
  papel: string;
  especificacaoPapel?: string;
}

export interface ProcessoJudicial extends BaseResponse {
  id: number;
  numeroPje: string;
  areaDireito: AreaDireito;
  orgaoJulgador: OrgaoJulgador;
  assunto: string;
  status: ProcessoStatus;
  dataDistribuicao: string;
  partesEnvolvidas: ParteEnvolvida[];
}

export interface ListarProcessosParams {
  pageIndex?: number;
  pageSize?: number;
  termo?: string;
  areaDireito?: AreaDireito;
  tribunal?: Tribunal;
  status?: ProcessoStatus;
  processoAdministrativoId?: number;
  // sort?: string[];
}

export interface ProcessoListItem {
  id: number;
  numeroPje: string;
  tribunal: Tribunal;
  areaDireito: AreaDireito;
  status: ProcessoStatus;
  assistidoNome: string;
  advogadoNome: string;
  estagiarioNome: string;
  prazoFinal: string;
}

export interface ProcessoJudicialSummary {
  id: number;
  numeroPje: string;
  orgaoJulgadorNome: string;
}
