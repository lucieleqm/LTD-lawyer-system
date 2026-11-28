import { BaseResponse } from '@/types/baseResponse';
import { OrgaoJulgadorSummary } from '../orgaos-julgadores/types';
import { AreaDireito, AreaDireitoSummary } from '../areas-direito/types';
import { ProcessoAdministrativoSummary } from '../processos-admistrativos/types';
import { PapelNoProcesso, StatusProcessoJudicial } from './enums';

export interface ParteEnvolvida {
  id: number;
  nome: string;
  papel: PapelNoProcesso;
  especificacaoPapel: string | null;
}

export interface ProcessoJudicial extends BaseResponse {
  id: number;
  numeroPje: string;
  processoAdministrativo: ProcessoAdministrativoSummary;
  areaDireito: AreaDireitoSummary;
  orgaoJulgador: OrgaoJulgadorSummary;
  dataDistribuicao: string | null;
  assunto: string | null;
  status: StatusProcessoJudicial;
  partes: ParteEnvolvida[];
}

export interface ProcessoListItem {
  id: number;
  numeroPje: string;
  assunto: string | null;
  status: StatusProcessoJudicial;
  orgaoJulgadorNome: string;
  areaDireitoNome: string;
  dataDistribuicao: string | null;
}

export interface ProcessoJudicialSummary {
  id: number;
  numeroPje: string;
  orgaoJulgadorNome: string;
}

export interface ParteRequest {
  nome: string;
  papel: PapelNoProcesso;
  especificacaoPapel?: string;
}

/** Cadastro direto de um processo que já existia. Petição inicial cria o processo ao protocolar. */
export interface ProcessoJudicialRequest {
  processoAdministrativoId: number;
  numeroPje: string;
  areaDireitoId: number;
  orgaoJulgadorId: number;
  dataDistribuicao?: string;
  assunto?: string;
  partes?: ParteRequest[];
}

/** O processo administrativo não muda depois de criado. `partes` omitido mantém as atuais. */
export type ProcessoJudicialUpdateRequest = Omit<
  ProcessoJudicialRequest,
  'processoAdministrativoId'
>;

export interface ProcessoJudicialFiltro {
  pageIndex?: number;
  pageSize?: number;
  processoAdministrativoId?: number;
  numeroPje?: string; // busca por prefixo
  areaDireitoId?: number;
  orgaoJulgadorId?: number;
  tribunalId?: number;
  status?: StatusProcessoJudicial;
  distribuidoDe?: string;
  distribuidoAte?: string;
}

// export interface ListarProcessosParams {
//   pageIndex?: number;
//   pageSize?: number;
//   termo?: string;
//   areaDireito?: AreaDireito;
//   tribunal?: Tribunal;
//   status?: ProcessoStatus;
//   processoAdministrativoId?: number;
//   // sort?: string[];
// }
