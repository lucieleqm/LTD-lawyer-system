package com.advocacia.estacio.modules.judicial.processojudicial;

import com.advocacia.estacio.infra.exceptions.ConflitoDeDadosException;
import com.advocacia.estacio.infra.security.AuthorizationUtils;
import com.advocacia.estacio.infra.security.SecurityUtils;
import com.advocacia.estacio.modules.judicial.areadireito.AreaDireitoService;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgador;
import com.advocacia.estacio.modules.judicial.orgaojulgador.OrgaoJulgadorService;
import com.advocacia.estacio.modules.membros.advogado.Advogado;
import com.advocacia.estacio.modules.membros.advogado.AdvogadoService;
import com.advocacia.estacio.modules.atendimento.assistido.Assistido;
import com.advocacia.estacio.modules.atendimento.assistido.AssistidoService;
import com.advocacia.estacio.modules.membros.estagiario.Estagiario;
import com.advocacia.estacio.modules.membros.estagiario.EstagiarioService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessoJudicialService {

	private final ProcessoJudicialRepository repository;
	private final AssistidoService assistidoService;
	private final AdvogadoService advogadoService;
	private final EstagiarioService estagiarioService;
	private final AreaDireitoService areaDireitoService;
	private final OrgaoJulgadorService orgaoJulgadorService;
	private final SecurityUtils securityUtils;
	private final AuthorizationUtils authz;

	@Transactional
	public ProcessoJudicialDTO.Response cadastrar(ProcessoJudicialDTO.CreateRequest req) {
		validarNumeroPjeUnico(req.numeroPje());

		var areaDireito = areaDireitoService.obterAtivaParaVinculo(req.areaDireitoId());
		var orgaoJulgador = orgaoJulgadorService.obterAtivaParaVinculo(req.orgaoJulgadorId());

		ProcessoJudicial processoJudicial = req.toEntity(areaDireito, orgaoJulgador);
		processoJudicial.atribuirNumeroDeProcesso(repository.obterProximoSequencial());
		return new ProcessoJudicialDTO.Response(repository.save(processoJudicial));
	}

	@Transactional(readOnly = true)
	public Page<ProcessoJudicialDTO.ListResponse> listar(ProcessoJudicialDTO.SearchFilter filtro, Pageable pageable) {
		boolean isAdmin = authz.isAdmin();
		Specification<ProcessoJudicial> spec = ProcessoJudicialSpecs.comFiltros(filtro);

		if(!isAdmin) {
			Long pessoaId = securityUtils.getIdPessoaLogada();
			spec = spec.and(ProcessoJudicialSpecs.envolvePessoa(pessoaId));
		}

		return repository.findAll(spec, pageable).map(ProcessoJudicialDTO.ListResponse::new);
	}

	@Transactional(readOnly = true)
	public ProcessoJudicialDTO.Response buscarDetalhesPorId(Long id) {
		var processo = repository.buscarDetalhesPorId(id)
				.orElseThrow(() -> new EntityNotFoundException("Processo não encontrado"));
		return new ProcessoJudicialDTO.Response(processo);
	}

	// Pendente de avaliação
//	@Transactional
//	public ProcessoJudicialDTO.Response atualizar(Long id, ProcessoJudicialDTO.UpdateRequest req) {
//		ProcessoJudicial processoJudicial = repository.findById(id)
//				.orElseThrow(() -> new EntityNotFoundException("Processo não encontrado"));
//
//		if (req.numeroProcessoPje() != null && !req.numeroProcessoPje().isBlank()
//				&& !req.numeroProcessoPje().equals(processoJudicial.getNumeroPje())) {
//			validarNumeroPjeUnico(req.numeroProcessoPje());
//		}
//
//		Assistido assistido = assistidoService.obterReferencia(req.assistidoId());
//		Advogado advogado = advogadoService.obterReferencia(req.advogadoId());
//		Estagiario estagiario = estagiarioService.obterReferecia(req.estagiarioId());
//
//		processoJudicial.atualizarDados(
//
//				req.numeroProcessoPje(),
//				req.areaDireito(),
//				req.assunto(),
//				req.status(),
//				req.prazoFinal()
//		);
//
//		if (req.partesEnvolvidas() != null) {
//			List<ParteEnvolvida> novasPartes = req.partesEnvolvidas().stream()
//					.map(ProcessoJudicialDTO.ParteEnvolvidaRequest::toEntity)
//					.toList();
//
//			processoJudicial.atualizarPartesEnvolvidas(novasPartes);
//		}
//
//		return new ProcessoJudicialDTO.Response(processoJudicial);
//	}

	public ProcessoJudicial obterEntidade(Long id) {
		return repository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Processo Judicial não encontrado"));
	}

	// ----------- MÉTODOS PRIVADOS AUXILIARES ----------------

	private void validarNumeroPjeUnico(String numeroPje) {
	if (numeroPje == null || numeroPje.isBlank()) {
		return;
	}

	if (repository.existsByNumeroPje(numeroPje)) {
		throw new ConflitoDeDadosException("Já existe um processo cadastrado com este número de PJe.");
	}
}
}
