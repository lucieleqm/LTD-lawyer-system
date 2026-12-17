import { BaseListParams } from '@/types/api';
import { AreaDireitoSummary } from '../areas-direito/types';
import { AssistidoListItem } from '../assistidos/types';
import { MotivoEncerramento, StatusProcessoAdministrativo } from './constants';

export interface ProcessoAdministrativoSummary {
  id: number;
  numero: string;
  titulo: string;
  assistidoNome: string;
}
export interface ProcessoAdministrativo {
  id: number;
  numero: string;
  titulo: string;
  descricao: string;
  status: StatusProcessoAdministrativo;
  assistido: AssistidoListItem;
  areaDireito: AreaDireitoSummary;
  equipe: EquipeAtual;
  motivoEncerramento: MotivoEncerramento;
  observacaoEncerramento: string;
  encerradoEm: string;
  criadoEm: string;
  atualizadoEm: string;
  criadoPor: string;
  atualizadoPor: string;
}

export interface ProcessoAdministrativoListResponse {
  id: number;
  numero: string;
  titulo: string;
  status: StatusProcessoAdministrativo;
  assistidoNome: string;
  areaDireitoNome: string;
  criadoEm: string;
}

export interface ProcessoAdministrativoSummary {
  id: number;
  numero: string;
  titulo: string;
  assistidoNome: string;
}

export interface ProcessoAdministrativoParams extends BaseListParams {
  areaDireito?: string;
  tribunal?: string;
  status?: StatusProcessoAdministrativo;
}

export type PapelCaso = 'PROFESSOR' | 'ADVOGADO';

export interface ResponsavelSummary {
  id: number;
  nome: string;
}

/** Responsável vigente de um papel, com o início da alocação. */
export interface ResponsavelAlocado extends ResponsavelSummary {
  desde: string;
}

export interface EquipeAtual {
  professor: ResponsavelAlocado | null;
  advogado: ResponsavelAlocado | null;
}

export interface AlocacaoEquipe {
  id: number;
  papel: PapelCaso;
  responsavel: ResponsavelSummary;
  criadoEm: string;
  encerradoEm: string | null;
  vigente: boolean;
  motivoTroca: string | null;
  criadoPor: string;
}

export interface AlocarRequest {
  papel: PapelCaso;
  responsavelId: number;
  motivoTroca?: string;
  reatribuirDemandasAbertas: boolean;
}
