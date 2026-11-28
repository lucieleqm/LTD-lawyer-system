import { formatarData } from '@/utils/formatters';
import { DetailField } from './DetailField';
import { DetailSection } from './DetailSection';

export interface DadosAuditoria {
  ativo?: boolean | null;
  criadoEm?: string | Date | null;
  criadoPor?: string | null;
  atualizadoEm?: string | Date | null;
  atualizadoPor?: string | null;
}

interface AuditoriaSectionProps {
  dados?: DadosAuditoria | null;
  title?: string;
}

export function AuditoriaSection({
  dados,
  title = 'Auditoria',
}: AuditoriaSectionProps) {
  if (!dados) {
    return null;
  }

  const temCampoAtivo =
    'ativo' in dados && dados.ativo !== undefined && dados.ativo !== null;

  return (
    <DetailSection title={title}>
      {temCampoAtivo && (
        <DetailField
          label="Status / Ativo"
          value={dados.ativo ? 'Sim' : 'Não'}
          span={{ base: 6, md: 6 }}
        />
      )}
      <DetailField
        label="Criado em"
        value={dados.criadoEm ? formatarData(dados.criadoEm) : undefined}
        span={{ base: 12, md: 6 }}
      />
      <DetailField
        label="Criado por"
        value={dados.criadoPor}
        span={{ base: 12, md: 6 }}
      />
      <DetailField
        label="Atualizado em"
        value={
          dados.atualizadoEm ? formatarData(dados.atualizadoEm) : undefined
        }
        span={{ base: 12, md: 6 }}
      />
      <DetailField
        label="Atualizado por"
        value={dados.atualizadoPor}
        span={{ base: 12, md: 6 }}
      />
    </DetailSection>
  );
}
