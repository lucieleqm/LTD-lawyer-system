import { ROLE, Role } from '@/constants/roles';

export const processosAdministrativosPermissions = {
  'processosAdministrativos:criar': [ROLE.COORDENADOR_DO_CURSO, ROLE.ADMIN],
  'processosAdministrativos:editar': [ROLE.COORDENADOR_DO_CURSO, ROLE.ADMIN],
  'processosAdministrativos:visualizar': [
    ROLE.COORDENADOR_DO_CURSO,
    ROLE.ADMIN,
    ROLE.ESTAGIARIO,
    ROLE.ADVOGADO,
  ],
  'processosAdministrativos:encerrar': [ROLE.ADMIN],
  'processosAdmnistrativos:alocar': [ROLE.ADMIN],
} as const satisfies Record<string, readonly Role[]>;
