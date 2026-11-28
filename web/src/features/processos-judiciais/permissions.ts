import { Role, ROLE } from '@/constants/roles';

export const processosJudiciaisPermissions = {
  'processosJudiciais:criar': [ROLE.COORDENADOR_DO_CURSO, ROLE.ADMIN],
  'processosJudiciais:editar': [ROLE.COORDENADOR_DO_CURSO, ROLE.ADMIN],
  'processosJudiciais:visualizar': [
    ROLE.COORDENADOR_DO_CURSO,
    ROLE.ADMIN,
    ROLE.ESTAGIARIO,
    ROLE.ADVOGADO,
  ],
} as const satisfies Record<string, readonly Role[]>;
