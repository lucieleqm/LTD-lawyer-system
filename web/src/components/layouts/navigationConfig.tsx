import {
  IconLayoutDashboard,
  IconUsers,
  IconFileText,
  IconClipboardList,
  IconSettings,
} from '@tabler/icons-react';
import { Role } from '@/constants/roles';
import { paths } from '@/routes/paths';
import { can, PermissionAction } from '@/permissions/permissions';

interface NavItem {
  label: string;
  icon?: React.ReactNode;
  to: string;
  requiredAction?: PermissionAction; // se omitido, qualquer um pode acessar
}

interface NavGroup {
  label: string;
  icon: React.ReactNode;
  items: NavItem[];
}

const groupSize = 20;

// itens q ficam soltos, fora de um grupo
const topLevelItems: NavItem[] = [
  {
    label: 'Dashboard',
    icon: <IconLayoutDashboard size={groupSize} />,
    to: paths.home,
  },
];

const navGroups: NavGroup[] = [
  {
    label: 'Casos',
    icon: <IconClipboardList size={groupSize} />,
    items: [
      {
        label: 'Assistidos',
        to: paths.assistidos.lista,
        requiredAction: 'assistidos:visualizar',
      },
      {
        label: 'Processos Administrativos',
        to: paths.processosAdministrativos.lista,
        requiredAction: 'processosAdministrativos:visualizar',
      },
      {
        label: 'Processos Judiciais',
        to: paths.processosJudiciais.lista,
        requiredAction: 'processosJudiciais:visualizar',
      },
    ],
  },
  {
    label: 'Trabalho',
    icon: <IconFileText size={groupSize} />,
    items: [
      {
        label: 'Demandas',
        to: paths.demandas.lista,
        requiredAction: 'demandas:visualizar',
      },
    ],
  },
  {
    label: 'Equipe',
    icon: <IconUsers size={groupSize} />,
    items: [
      {
        label: 'Equipe Administrativa',
        to: paths.administrativo.lista,
        requiredAction: 'administrativo:visualizar',
      },
      {
        label: 'Professores',
        to: paths.professores.lista,
        requiredAction: 'professores:visualizar',
      },
      {
        label: 'Estagiários',
        to: paths.estagiarios.lista,
        requiredAction: 'estagiarios:visualizar',
      },
      {
        label: 'Advogados',
        to: paths.advogados.lista,
        requiredAction: 'advogados:visualizar',
      },
    ],
  },
  {
    label: 'Sistema',
    icon: <IconSettings size={groupSize} />,
    items: [
      {
        label: 'Tribunais',
        to: paths.tribunais.lista,
        requiredAction: 'tribunais:visualizar',
      },
      {
        label: 'Órgãos Julgadores',
        to: paths.orgaosJulgadores.lista,
        requiredAction: 'orgaosJulgadores:visualizar',
      },
      {
        label: 'Áreas do Direito',
        to: paths.areasDireito.lista,
        requiredAction: 'areasDireito:visualizar',
      },
      {
        label: 'Configurações',
        to: paths.configuracoes,
        requiredAction: 'configuracoes:visualizar',
      },
    ],
  },
];

function filtrarItens(items: NavItem[], role: Role): NavItem[] {
  return items.filter(
    (item) => !item.requiredAction || can(role, item.requiredAction),
  );
}

export function getNavigationForRole(role: Role) {
  const grupos = navGroups
    .map((grupo) => ({ ...grupo, items: filtrarItens(grupo.items, role) }))
    .filter((grupo) => grupo.items.length > 0); // esconde o grupo inteiro se não sobrar nenhum item

  return {
    topLevelItems: filtrarItens(topLevelItems, role),
    navGroups: grupos,
  };
}
