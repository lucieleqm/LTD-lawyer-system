package com.advocacia.estacio.modules.atendimento.assistido;

import com.advocacia.estacio.infra.exceptions.RegraDeNegocioException;
import com.advocacia.estacio.modules.identidade.pessoa.enderecos.EnderecoService;
import com.advocacia.estacio.shared.pagination.Paginacao;
import com.advocacia.estacio.shared.pagination.SliceResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.advocacia.estacio.modules.identidade.pessoa.enderecos.Endereco;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssistidoService {

	private final AssistidoRepository assistidoRepository;
	private final EnderecoService enderecoService;

	@Transactional
	public AssistidoDTO.Response cadastrar(AssistidoDTO.CreateRequest req) {
		Endereco endereco = enderecoService.cadastrar(req.endereco());
		Assistido assistido = req.toEntity(endereco);
		assistido = assistidoRepository.save(assistido);
		return new AssistidoDTO.Response(assistido);
	}

	@Transactional(readOnly = true)
	public SliceResponse<AssistidoDTO.Summary> listarOpcoes(String nome, int page) {
		Pageable pageable = Paginacao.opcoes(page, Sort.by("pessoa.nome").ascending().and(Sort.by("id")));
		String filtro = (nome == null) ? "" : nome.trim();

		return SliceResponse.de(
				assistidoRepository.buscarOpcoesPorNome(filtro, pageable),
				AssistidoDTO.Summary::new
		);
	}

	@Transactional(readOnly = true)
	public Page<AssistidoDTO.ListResponse> listar(AssistidoDTO.SearchFilter filtro, Pageable pageable) {
		return assistidoRepository.buscarPorTermoGlobal(filtro.termo(), pageable)
				.map(AssistidoDTO.ListResponse::new);
	}

	@Transactional(readOnly = true)
	public AssistidoDTO.Response buscarPorId(Long id) {
		var assistido = assistidoRepository.buscarDetalhesPorId(id)
				.orElseThrow(() -> new EntityNotFoundException("Assistido não encontrado!"));
		return new AssistidoDTO.Response(assistido);
	}

	@Transactional
	public AssistidoDTO.Response atualizar(Long id, AssistidoDTO.UpdateRequest req) {
		Assistido assistido = buscarAssistidoPorId(id);
		assistido.atualizarDados(
				req.nome(),
				req.telefone(),
				req.dataNascimento(),
				req.matricula(),
				req.profissao(),
				req.nacionalidade(),
				req.naturalidade(),
				req.estadoCivil()
		);

		Endereco endereco = enderecoService.cadastrarOuAtualizar(assistido.getPessoa().getEndereco(), req.endereco());
		assistido.getPessoa().vincularEndereco(endereco);

		return new AssistidoDTO.Response(assistido);
	}

	@Transactional(readOnly = true)
	public Assistido obterAtivoParaVinculo(Long id) {
		Assistido assistido = buscarAssistidoPorId(id);
		if (!assistido.isAtivo()) {
			throw new RegraDeNegocioException(
					"Não é possível vincular um assistido arquivado a novos cadastros.");
		}
		return assistido;
	}

	/**
	 * Retorna apenas a referência (Proxy) da entidade Assistido para vincular relacionamentos.
	 * NÃO executa um SELECT no banco de dados, bom para performance.
	 * @param id
	 * @return um proxy da entidade com o identificador fornecido.
	 */
	public Assistido obterReferencia(Long id) {
		return assistidoRepository.getReferenceById(id);
	}

	// --- MÉTODOS PRIVADOS (Auxiliares internos) ---

	/**
	 * Centraliza a busca e a regra de "Não Encontrado",
	 * evitando duplicação de código.
	 */
	private Assistido buscarAssistidoPorId(Long id) {
		return assistidoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Assistido não encontrado"));
	}

}
