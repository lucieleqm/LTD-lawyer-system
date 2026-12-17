import { useZodForm } from '@/hooks/useZodForm';
import {
  AtualizarProcessoAdministrativoRequest,
  atualizarProcessoAdministrativoSchema,
  CriarProcessoAdministrativoRequest,
  criarProcessoAdministrativoSchema,
} from '../schemas/processoAdministativoschema';
import { Form } from '@/components/ui/form/Form';
import { Button, Grid, Stack } from '@mantine/core';
import { FormSection } from '@/components/ui/form/FormSection';
import { AsyncSelect } from '@/components/ui/form/AsyncSelect';
import { Textarea } from '@/components/ui/form/TextArea';
import { Input } from '@/components/ui/form/Input';
import { assistidosService } from '@/features/assistidos/services/assistidosService';
import { areasDireitoService } from '@/features/areas-direito/services/areasDireitoService';

interface ProcessoAdministrativoFormProps {
  valoresIniciais?: Partial<
    CriarProcessoAdministrativoRequest & AtualizarProcessoAdministrativoRequest
  >;
  onSubmit: (dados: any) => Promise<void>;
  modo: 'criar' | 'editar';
}

export function ProcessoAdministrativoForm({
  valoresIniciais,
  onSubmit,
  modo,
}: ProcessoAdministrativoFormProps) {
  const schema =
    modo === 'criar'
      ? criarProcessoAdministrativoSchema
      : atualizarProcessoAdministrativoSchema;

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
            <Grid.Col span={{ base: 12, md: 6 }}>
              <AsyncSelect
                name="assistidoId"
                label="Assistido"
                fetchData={assistidosService.listarOpcoes}
                withAsterisk
              />
            </Grid.Col>

            <Grid.Col span={{ base: 12, md: 6 }}>
              <AsyncSelect
                name="areaDireitoId"
                label="Área do Direito"
                fetchData={areasDireitoService.listarOpcoes}
                withAsterisk
              />
            </Grid.Col>

            <Grid.Col span={12}>
              <Input name="titulo" label="Título" withAsterisk />
            </Grid.Col>

            <Grid.Col span={12}>
              <Textarea name="descricao" label="Descrição" />
            </Grid.Col>
          </Grid>
        </FormSection>

        <Button type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Salvando...' : textoBotao}
        </Button>
      </Stack>
    </Form>
  );
}
