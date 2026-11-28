// import { useNavigate, useParams } from 'react-router-dom';
// import { ProcessoJudicial } from '../types';
// import { useEffect, useState } from 'react';
// import {
//   areaDireitoLabel,
//   papelNoProcessoLabel,
//   tribunalLabel,
// } from '../constants';

// import { AtualizarProcessoRequest } from '../schema';
// import { notifications } from '@mantine/notifications';
// import { paths } from '@/routes/paths';
// import { EmptyState } from '@/components/ui/EmptyState';
// import { PageHeader } from '@/components/ui/PageHeader';
// import { ProcessoJudicialForm } from '../components/ProcessoForm';
// import { LoadingState } from '@/components/ui/LoadingState';
// import { processosJudiciaisService } from '../services/processosJudiciaisService';

// function paraValoresDoForm(processo: ProcessoJudicial) {
//   return {
//     numeroProcessoPje: processo.numeroProcessoPje,
//     areaDireito: processo.areaDireito,
//     tribunal: processo.tribunal,
//     assunto: processo.assunto,
//     vara: processo.vara,
//     status: processo.status,
//     estagiarioId: processo.estagiarioId,
//     estagiarioNome: processo.estagiarioNome,
//     advogadoId: processo.advogadoId,
//     advogadoNome: processo.advogadoNome,
//     assistidoId: processo.assistidoId,
//     assistidoNome: processo.assistidoNome,
//     partesEnvolvidas: processo.partesEnvolvidas,
//     prazoFinal: processo.prazoFinal,
//   };
// }

// export default function EditarProcessoPage() {
//   const { id } = useParams<{ id: string }>();
//   const navigate = useNavigate();

//   const [processo, setProcesso] = useState<ProcessoJudicial | null>(null);
//   const [isLoading, setIsLoading] = useState(true);

//   const opcoesPapeis = Object.entries(papelNoProcessoLabel).map(
//     ([value, label]) => ({ value, label }),
//   );

//   useEffect(() => {
//     if (!id) return;

//     processosJudiciaisService
//       .buscarPorId(Number(id))
//       .then(setProcesso)
//       .finally(() => setIsLoading(false));
//   }, [id]);

//   async function handleSalvar(dados: AtualizarProcessoRequest) {
//     await processosJudiciaisService.atualizar(Number(id), dados);
//     notifications.show({
//       message: 'Processo atualizado com sucesso',
//       color: 'teal',
//     });
//     navigate(paths.processos.lista);
//   }

//   if (isLoading) {
//     return <LoadingState />;
//   }

//   if (!processo) {
//     return <EmptyState message="Processo não encontrado." />;
//   }

//   return (
//     <div>
//       <PageHeader title="Editar Processo Judicial" />
//       <ProcessoJudicialForm
//         modo="editar"
//         valoresIniciais={paraValoresDoForm(processo)}
//         onSubmit={handleSalvar}
//         opcoesPapeis={opcoesPapeis}
//       />
//     </div>
//   );
// }
