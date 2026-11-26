package com.advocacia.estacio.services;

import java.util.List;

import com.advocacia.estacio.modules.judicial.processojudicial.AreaDireito;
import com.advocacia.estacio.modules.judicial.processojudicial.StatusProcessoJudicial;
import com.advocacia.estacio.modules.judicial.processojudicial.Tribunal;
import com.advocacia.estacio.modules.membros.advogado.AdvogadoService;
import com.advocacia.estacio.modules.atendimento.assistido.AssistidoService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;

import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.membros.estagiario.Estagiario;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.modules.estagiarios.EstagiarioRepository;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicialRepository;
import com.advocacia.estacio.utils.TestUtil;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProcessoJudicialServiceTest {
	
	@Autowired
	ProcessoService processoService;
	
	@Autowired
	ProcessoJudicialRepository processoJudicialRepository;
	
	@Autowired
	AdvogadoService advogadoService;
	
	@Autowired
	AssistidoService assistidoService;
	
	@Autowired
	EstagiarioRepository estagiarioRepository;
	
	@Autowired
	TestUtil testUtil;

	@Test
	@Order(1)
	void deveDeletar_TodosOsDados_AntesDostestes() {
		testUtil.deleteAll();
	}
	
	@Test
	@Order(2)
	@DisplayName("Deve Salvar Processo No Banco de Dados Pelo Service")
	void salvar_processo() {
		assertEquals(0, processoJudicialRepository.count());
		
		Long assistidoId = assistidoService.salvar(testUtil.getAssistidoDto()).getId();
		Long advogadoId = advogadoService.salvar(testUtil.getAdvogadoDto()).getId();
		Long estagiarioId = estagiarioRepository.save(testUtil.getEstagiario()).getId();
		
		ProcessoRequestDto request = new ProcessoRequestDto(assistidoId, "2543243", "Seguro de Carro", "23423ee23", "Júlio", advogadoId, estagiarioId, "Civil", "Estadual", "25/10/2025");
		
		ProcessoJudicial processoJudicial = processoService.salvar(request);
		
		assertEquals("Ana Carla", processoJudicial.getAssistido().getNome());
		assertEquals("Seguro de Carro", processoJudicial.getAssunto());
		assertEquals("23423ee23", processoJudicial.getVara());
		assertEquals("2025-10-25", processoJudicial.getPrazoFinal().toString());
		assertEquals("Júlio", processoJudicial.getResponsavel());
		assertEquals("Carlos Silva", processoJudicial.getAdvogado().getNome());
		assertNotNull(processoJudicial.getNumeroDoProcesso());

		assertEquals(1, processoJudicialRepository.count());
	}
	
	@Test
	@DisplayName("Deve Buscar Processos Por Status No Banco de Dados Pelo Service")
	void buscar_processos_por_status() {
		
		Page<ProcessoDto> processos = processoService.buscarProcessosPorStatusDoProcesso("Tramitando", 0, 20);
		
		assertNotNull(processos);
		assertEquals(1, processos.getContent().size());
        assertFalse(processos.isEmpty());
	}

	@Test
	@DisplayName("Deve Buscar TODOS os Processos Paginados e Dados Pelo Service")
	void buscar_todos_processos() {

		Page<ProcessoJudicial> processos = processoService.findAll(0, 20);

		assertNotNull(processos);
		assertFalse(processos.isEmpty());
	}
	
	@Test
	@DisplayName("Deve Buscar Processo Por Numero Do Processo No Banco de Dados Pelo Status")
	void buscar_processo_por_numero_do_processo() {
		
		String numeroDoProcesso = processoJudicialRepository.findAll().get(0).getNumeroDoProcesso();
		Page<ProcessoJudicial> processos = processoService.buscarProcesso(numeroDoProcesso, 0, 10);
		
		assertNotNull(processos);
        assertFalse(processos.getContent().isEmpty());
		assertNotNull(processos.getContent().get(0).getAssunto(), "Seguro de Carro");
	}
	
	@Test
	@DisplayName("Deve Atualizar Estagiario No Processo Pelo Service")
	void atualizar_estagiario_no_processo() {
		
		assertEquals(1, processoJudicialRepository.count());
		
		ProcessoJudicial processoJudicial = processoJudicialRepository.findAll().get(0);
		Advogado advogado = advogadoService.buscarPorId(processoJudicial.getAdvogado().getId());
		Assistido assistido = assistidoService.buscarPorId(processoJudicial.getAssistido().getId());
		Estagiario estagiario = estagiarioRepository.save(testUtil.getEstagiario2());
		
		ProcessoUpdate dto = new ProcessoUpdate(processoJudicial.getAssistido().getId(),
				"23232323", "32323232", "Seguro de celular", "132132", "11/12/2025", advogado.getNome(), 
				advogado.getId(), estagiario.getId(), "Previdenciário", "Federal", 
				"Tramitando", null);
		
		processoJudicial = processoService.atualizarProcesso(processoJudicial.getId(), dto);
		
		assertEquals(processoJudicial.getAssistido(), assistido);
		assertEquals("23232323", processoJudicial.getNumeroDoProcesso());
		assertEquals("32323232", processoJudicial.getNumeroDoProcessoPje());
		assertEquals("Seguro de celular", processoJudicial.getAssunto());
		assertEquals("132132", processoJudicial.getVara());
		assertEquals("2025-12-11", processoJudicial.getPrazoFinal().toString());
		assertEquals(processoJudicial.getResponsavel(), advogado.getNome());
		assertEquals(processoJudicial.getAdvogado(), advogado);
		assertEquals(processoJudicial.getEstagiario(), estagiario);
		assertEquals("Previdenciário", processoJudicial.getAreaDoDireito().getDescricao());
		assertEquals("Federal", processoJudicial.getTribunal().getDescricao());
		assertEquals("Tramitando", processoJudicial.getStatusDoProcesso().getStatus());
		
		assertEquals(1, processoJudicialRepository.count());
	}

	@Test
	@DisplayName("Deve buscar Areas do Direito")
	void buscar_estado_civis() {
		List<AreaDireito> areasDoDireito = processoService.getAreasDoDireito();

		assertEquals(AreaDireito.CIVIL, areasDoDireito.get(0));
		assertEquals(AreaDireito.TRABALHISTA, areasDoDireito.get(1));
		assertEquals(AreaDireito.PREVIDENCIARIO, areasDoDireito.get(2));
	}

	@Test
	@DisplayName("Deve buscar Tribunais")
	void buscar_tribunais() {
		List<Tribunal> tribunais = processoService.getTribunais();

		assertEquals(Tribunal.ESTADUAL, tribunais.get(0));
		assertEquals(Tribunal.FEDERAL, tribunais.get(1));
		assertEquals(Tribunal.TRABALHO, tribunais.get(2));
	}

	@Test
	@DisplayName("Deve buscar Status do Processo")
	void buscar_status_processo() {
		List<StatusProcessoJudicial> statusProcessoJudicials = processoService.getProcessoStatus();

		assertEquals(StatusProcessoJudicial.TRAMITANDO, statusProcessoJudicials.get(0));
		assertEquals(StatusProcessoJudicial.SUSPENSO, statusProcessoJudicials.get(1));
		assertEquals(StatusProcessoJudicial.ARQUIVADO, statusProcessoJudicials.get(2));
	}
}
