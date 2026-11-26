package com.advocacia.estacio.exceptions;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicial;
import com.advocacia.estacio.modules.judicial.processojudicial.ProcessoJudicialRepository;
import com.advocacia.estacio.services.ProcessoService;
import com.advocacia.estacio.utils.TestUtil;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProcessoJudicialExceptionTest {
	
	@Autowired
	ProcessoService processoService;
	
	@Autowired
	ProcessoJudicialRepository processoJudicialRepository;
	
	@Autowired
	TestUtil testUtil;
	
	ProcessoJudicial processoJudicial;
	
	@BeforeEach
	void setUp() {
		testUtil.deleteAll();
	}

	@Test
	@DisplayName("Deve lançar exceção EntidadeNaoEncontradaException ao buscar Processo por Id")
	void entidadeNaoEncontradaException_por_id() {
		assertThrows(EntidadeNaoEncontradaException.class, () -> processoService.buscarPorId(70L));
	}
	
	@Test
	@DisplayName("Deve lançar exceção EntidadeNaoEncontradaException ao buscar Processo por Número Do Processo")
	void entidadeNaoEncontradaException_por_numero_do_processo() {
		assertThrows(EntidadeNaoEncontradaException.class, () -> processoService.buscarPorNumeroDoProcesso("123432"));
	}
	
	@Test
	@DisplayName("Deve lançar exceção NumeroDoProcessoExistenteException ao tentar validar Numero Do Processo já cadastrado")
	void NumeroDoProcessoExistenteException_apos_validar() {

		ProcessoJudicial processoJudicial = processoJudicialRepository.save(testUtil.getProcesso());
		
		assertTrue(processoJudicialRepository.existsByNumeroDoProcesso(processoJudicial.getNumeroDoProcesso()));
		assertThrows(NumeroDoProcessoExistenteException.class, () -> processoService.validarProcesso(processoJudicial));
	}
	
	@Test
	@DisplayName("Deve lançar exceção NumeroDoProcessoExistenteException ao tentar salvar Processo Com Numero Do Processo já cadastrado")
	void NumeroDoProcessoExistenteException_apos_salvar() {

		ProcessoJudicial processoJudicial = processoJudicialRepository.save(testUtil.getProcesso());
		ProcessoRequestDto request = new ProcessoRequestDto(processoJudicial);
		
		assertTrue(processoJudicialRepository.existsByNumeroDoProcesso(processoJudicial.getNumeroDoProcesso()));
		assertThrows(NumeroDoProcessoExistenteException.class, () -> testUtil.salvar(request));
	}
}
