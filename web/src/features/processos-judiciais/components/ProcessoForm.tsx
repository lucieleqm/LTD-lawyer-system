import { useZodForm } from '@/hooks/useZodForm';
import {
  AtualizarProcessoRequest,
  atualizarProcessoSchema,
  CriarProcessoRequest,
  criarProcessoSchema,
} from '../schema';
import { Form } from '@/components/ui/form/Form';
import { Button, Grid, Stack } from '@mantine/core';
import { FormSection } from '@/components/ui/form/FormSection';
import { AsyncSelect } from '@/components/ui/form/AsyncSelect';
import { Textarea } from '@/components/ui/form/TextArea';
import { Input } from '@/components/ui/form/Input';
import { PartesEnvolvidasSection } from './PartesEnvolvidasSection';
import { areasDireitoService } from '@/features/areas-direito/services/areasDireitoService';
import { orgaosJulgadoresService } from '@/features/orgaos-julgadores/services/orgaosJulgadoresService';

interface ProcessoFormProps {
  valoresIniciais?: Partial<CriarProcessoRequest & AtualizarProcessoRequest>;
  onSubmit: (dados: any) => Promise<void>;
  modo: 'criar' | 'editar';
  opcoesPapeis?: Array<{ value: string; label: string }>;
}

export function ProcessoJudicialForm({
  valoresIniciais,
  onSubmit,
  modo,
  opcoesPapeis = [],
}: ProcessoFormProps) {
  const schema =
    modo === 'criar' ? criarProcessoSchema : atualizarProcessoSchema;

  const methods = useZodForm(schema, {
    defaultValues: valoresIniciais,
  });

  const { isSubmitting } = methods.formState;

  const textoBotao = modo === 'criar' ? 'Cadastrar' : 'Salvar Alterações';

  return (
    <Form methods={methods} onSubmit={onSubmit}>
      <Stack gap="lg">
        <FormSection legend="Dados">
          <Grid>
            <Grid.Col span={{ base: 12, md: 12 }}>
              <Input name="numeroPje" label="Número no PJE" withAsterisk />
            </Grid.Col>

            <Grid.Col span={{ base: 12, md: 6 }}>
              <AsyncSelect
                name="areaDireitoId"
                label="Área do Direito"
                fetchData={areasDireitoService.listarOpcoes}
                withAsterisk
              />
            </Grid.Col>

            <Grid.Col span={{ base: 12, md: 6 }}>
              <AsyncSelect
                name="orgaoJulgadorId"
                label="Órgão Julgador"
                fetchData={orgaosJulgadoresService.listarOpcoes}
                withAsterisk
              />
            </Grid.Col>

            <Grid.Col span={{ base: 12 }}>
              <Input //quando o tribunal atribuiu o órgão
                name="dataDistribuicao"
                label="Data de Distribuição"
                type="date"
              />

              <Grid.Col span={12}>
                <Textarea name="assunto" label="Assunto" />
              </Grid.Col>
            </Grid.Col>
          </Grid>
        </FormSection>

        <PartesEnvolvidasSection opcoesPapeis={opcoesPapeis} />

        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Salvando...' : textoBotao}
        </Button>
      </Stack>
    </Form>
  );
}
