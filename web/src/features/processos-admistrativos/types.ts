import { AreaDireitoSummary } from '../areas-direito/types';
import { AssistidoListItem } from '../assistidos/types';
import { MotivoEncerramento, StatusProcessoAdministrativo } from './constants';

export interface ProcessoAdministrativo {
  id: number;
  numero: string;
  titulo: string;
  descricao: string | null;
  status: StatusProcessoAdministrativo;
  assistido: AssistidoListItem;
  areaDireito: AreaDireitoSummary;
  motivoEncerramento: MotivoEncerramento | null;
  observacaoEncerramento: string | null;
  encerradoEm: string | null;
  criadoEm: string;
  atualizadoEm: string | null;
  criadoPor: string;
  atualizadoPor: string | null;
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
