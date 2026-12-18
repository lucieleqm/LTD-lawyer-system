import { assistidosPaths } from '@/features/assistidos/paths';
import { demandasPaths } from '@/features/demandas/paths';
import { processosAdministrativosPaths } from '@/features/processos-administrativos/paths';
import { processosJudiciaisPaths } from '@/features/processos-judiciais/paths';



export const paths = {
  login: '/login',
  esqueciSenha: '/esqueci-senha',
  redefinirSenha: '/redefinir-senha',
  acessoNegado: '/acesso-negado',
  home: '/',
  administrativo: {
    lista: '/administrativo',
    detalhe: (id: string | number) => `/administrativo/${id}`,
    novo: '/administrativo/novo',
    editar: (id: string | number) => `/administrativo/${id}/editar`,
  },
  processosJudiciais: processosJudiciaisPaths,
  processos: {
    lista: '/processos',
    detalhe: (id: string | number) => `/processos/${id}`,
    novo: '/processos/novo',
    editar: (id: string | number) => `/processos/${id}/editar`,
  },
  processosAdministrativos: processosAdministrativosPaths,
  orgaosJulgadores: {
    lista: '/orgaos-julgadores',
    detalhe: (id: string | number) => `/orgaos-julgadores/${id}`,
    novo: '/orgaos-julgadores/novo',
    editar: (id: string | number) => `/orgaos-julgadores/${id}/editar`,
  },
  areasDireito: {
    lista: '/areas-direito',
    detalhe: (id: string | number) => `/areas-direito/${id}`,
    novo: '/areas-direito/novo',
    editar: (id: string | number) => `/areas-direito/${id}/editar`,
  },
  tribunais: {
    lista: '/tribunais',
    detalhe: (id: string | number) => `/tribunais/${id}`,
    novo: '/tribunais/novo',
    editar: (id: string | number) => `/tribunais/${id}/editar`,
  },
  demandas: demandasPaths,
  estagiarios: {
    lista: '/estagiarios',
    detalhe: (id: string | number) => `/estagiarios/${id}`,
    novo: '/estagiarios/novo',
    editar: (id: string | number) => `/estagiarios/${id}/editar`,
  },
  professores: {
    lista: '/professores',
    detalhe: (id: string | number) => `/professores/${id}`,
    novo: '/professores/novo',
    editar: (id: string | number) => `/professores/${id}/editar`,
  },
  advogados: {
    lista: '/advogados',
    detalhe: (id: string | number) => `/advogados/${id}`,
    novo: '/advogados/novo',
    editar: (id: string | number) => `/advogados/${id}/editar`,
  },
  funcionarios: {
    lista: '/funcionarios',
    detalhe: (id: string | number) => `/funcionarios/${id}`,
    novo: '/funcionarios/novo',
    editar: (id: string | number) => `/funcionarios/${id}/editar`,
  },
  assistidos: assistidosPaths,
  configuracoes: '/configuracoes',
  usuarios: '/usuarios',
} as const;
