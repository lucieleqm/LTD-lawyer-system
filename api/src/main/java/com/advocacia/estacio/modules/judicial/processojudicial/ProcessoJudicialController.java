package com.advocacia.estacio.modules.judicial.processojudicial;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;


@RestController
@RequestMapping("api/v1/processos-judiciais")
@RequiredArgsConstructor
public class ProcessoJudicialController {

	private final ProcessoJudicialService processoJudicialService;

	@PostMapping
	public ResponseEntity<ProcessoJudicialDTO.Response> cadastrar(
			@RequestBody @Valid ProcessoJudicialDTO.CreateRequest req, UriComponentsBuilder uriBuilder) {
        var response = processoJudicialService.cadastrar(req);
        var uri = uriBuilder.path("/api/v1/processos-judiciais/{id}").buildAndExpand(response.id()).toUri();
		return ResponseEntity.created(uri).body(response);
	}

	@GetMapping
	public ResponseEntity<Page<ProcessoJudicialDTO.ListResponse>> listar(
			ProcessoJudicialDTO.SearchFilter filtro,
			@PageableDefault(size = 20, direction = Sort.Direction.DESC) Pageable pageable
	) {
		var pages = processoJudicialService.listar(filtro, pageable);
		return ResponseEntity.ok(pages);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProcessoJudicialDTO.Response> buscarPorId(@PathVariable Long id) {
		var dto  = processoJudicialService.buscarDetalhesPorId(id);
		return ResponseEntity.ok(dto);
	}

//	@PutMapping("/{id}")
//	public ResponseEntity<ProcessoJudicialDTO.Response> atualizar(
//			@PathVariable Long id, @RequestBody @Valid ProcessoJudicialDTO.UpdateRequest request
//	) {
//		ProcessoJudicialDTO.Response response = processoJudicialService.atualizar(id, request);
//		return ResponseEntity.ok(response);
//	}
}
