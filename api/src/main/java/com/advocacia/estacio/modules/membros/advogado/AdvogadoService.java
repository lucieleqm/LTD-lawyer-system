package com.advocacia.estacio.modules.membros.advogado;


import com.advocacia.estacio.modules.identidade.pessoa.enderecos.Endereco;
import com.advocacia.estacio.modules.identidade.pessoa.enderecos.EnderecoService;
import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import com.advocacia.estacio.modules.identidade.usuario.UsuarioRole;
import com.advocacia.estacio.modules.identidade.usuario.UsuarioService;
import com.advocacia.estacio.shared.pagination.Paginacao;
import com.advocacia.estacio.shared.pagination.SliceResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdvogadoService {
	private final AdvogadoRepository advogadoRepository;
	private final UsuarioService usuarioService;
	private final EnderecoService enderecoService;

	@Transactional
	public AdvogadoDTO.Response cadastrar(AdvogadoDTO.CreateRequest req) {
		Endereco endereco = enderecoService.cadastrar(req.endereco());
		Usuario usuario = usuarioService.cadastrar(req.email(), req.senha(), UsuarioRole.ADVOGADO);
		Advogado advogado = req.toEntity(usuario, endereco);
		advogado = advogadoRepository.save(advogado);

		return new AdvogadoDTO.Response(advogado);
	}

	@Transactional(readOnly = true)
	public Page<AdvogadoDTO.ListResponse> listar(AdvogadoDTO.SearchFilter filtro, Pageable pageable) {
		return advogadoRepository.buscarComFiltros(filtro.nome(), filtro.usuarioStatus(), pageable)
				.map(AdvogadoDTO.ListResponse::new);
	}

	@Transactional(readOnly = true)
	public SliceResponse<AdvogadoDTO.Summary> listarOpcoes(String nome, int page) {
		Pageable pageable = Paginacao.opcoes(page, Sort.by("pessoa.nome").ascending().and(Sort.by("id")));
		String filtro = (nome == null) ? "" : nome.trim();

		return SliceResponse.de(
				advogadoRepository.buscarOpcoesPorNome(filtro, pageable),
				AdvogadoDTO.Summary::new
		);
	}

	@Transactional(readOnly = true)
	public AdvogadoDTO.Response buscarPorId(Long id) {
		Advogado advogado = advogadoRepository.buscarDetalhesPorId(id)
				.orElseThrow(() -> new EntityNotFoundException("Advogado não encontrado."));
		return new AdvogadoDTO.Response(advogado);
	}

	@Transactional
	public AdvogadoDTO.Response atualizar(Long id, AdvogadoDTO.UpdateRequest req) {
		Advogado advogado = buscarAdvogadoPorId(id);
		advogado.atualizarDados(req.nome(), req.telefone(), req.dataNascimento());

		Endereco endereco = enderecoService.cadastrarOuAtualizar(advogado.getPessoa().getEndereco(), req.endereco());
		advogado.getPessoa().vincularEndereco(endereco);

		return new AdvogadoDTO.Response(advogado);
	}

	@Transactional(readOnly = true)
	public Advogado obterAtivoParaVinculo(Long id) {
		Advogado advogado = buscarAdvogadoPorId(id);
//		if (!advogado.isAtivo()) {
//			throw new RegraDeNegocioException(
//					"Não é possível vincular um advogado arquivado a novos cadastros.");
//		}
		return advogado;
	}

	/**
	 * Retorna apenas a referência (Proxy) da entidade Advogado para uso em chaves estrangeiras.
	 * NÃO executa um SELECT no banco de dados.
	 */
	public Advogado obterReferencia(Long id) {
		return advogadoRepository.getReferenceById(id);
	}

	// --- MÉTODOS PRIVADOS (Auxiliares internos) ---

	/**
	 * Centraliza a busca e a regra de "Não Encontrado",
	 * evitando duplicação de código.
	 */
	private Advogado buscarAdvogadoPorId(Long id) {
		return advogadoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Advogado não encontrado"));
	}
}
