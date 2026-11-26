export const MSG_VALIDACAO = {
  obrigatorio: 'Campo obrigatório',
  selecione: 'Selecione uma opção',
  maxCaracteres: (n: number) => `Use no máximo ${n} caracteres`,
  minCaracteres: (n: number) => `Use no mínimo ${n} caracteres`,
  emailInvalido: 'Informe um e-mail válido',
  cpfInvalido: 'Informe um CPF válido',
  telefoneInvalido: 'Informe um telefone com DDD',
  dataInvalida: 'Informe uma data válida',
  dataFutura: 'A data não pode ser no futuro',
  senhasDiferentes: 'As senhas não conferem',
  numeroPositivo: 'Informe um número maior que zero',
} as const;

export const MSG_SUCESSO = {
  cadastro: 'Cadastro realizado com sucesso',
  alteracao: 'Alterações salvas com sucesso',
  arquivado: 'Registro arquivado',
  reativado: 'Registro reativado',
  exclusao: 'Registro excluído',
} as const;

// Mensagens de erro de fallback, caso não seja possível obter a mensagem de erro do backend
export const MSG_ERRO = {
  generico: 'Ocorreu um erro inesperado. Tente novamente.',
  rede: 'Não foi possível conectar ao servidor. Verifique sua conexão.',
  sessaoExpirada: 'Sua sessão expirou. Faça login novamente.',
  semPermissao: 'Você não tem permissão para esta ação.',
  naoEncontrado: 'Registro não encontrado.',
  carregamento: 'Não foi possível carregar os dados.',
} as const;

export const MSG_CONFIRMACAO = {
  arquivar: {
    titulo: 'Arquivar registro?',
    corpo:
      'Ele deixará de aparecer nas listas de seleção, mas continuará nos registros já vinculados.',
  },
  excluir: {
    titulo: 'Excluir registro?',
    corpo: 'Esta ação não pode ser desfeita.',
  },
  descartar: {
    titulo: 'Descartar alterações?',
    corpo: 'As alterações não salvas serão perdidas.',
  },
} as const;

export const MSG_VAZIO = {
  semResultados: 'Nenhum resultado encontrado',
  semRegistros: 'Nenhum registro cadastrado',
  buscaSemResultado: 'Nenhum resultado para a busca',
  digiteParaBuscar: 'Digite para buscar...',
  carregando: 'Carregando...',
} as const;

export const LABEL_ACAO = {
  salvar: 'Salvar',
  cancelar: 'Cancelar',
  editar: 'Editar',
  arquivar: 'Arquivar',
  reativar: 'Reativar',
  excluir: 'Excluir',
  voltar: 'Voltar',
  confirmar: 'Confirmar',
} as const;
