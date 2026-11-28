package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Perfis e autoria são verificados no service. A criação e a listagem de um processo usam
 * a rota do processo judicial; o restante usa a rota da própria movimentação.
 */
@Tag(name = "Movimentação", description = "Linha do tempo dos processos judiciais, com prazos e conferência")
@RestController
@RequestMapping("/api/v1")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class MovimentacaoController {

    private final MovimentacaoService service;

    @Operation(summary = "Registra uma movimentação do tribunal",
            description = "Transcrição manual de um ato visto no PJe. Prazo e providência são opcionais.")
    @PostMapping("/processos-judiciais/{processoJudicialId}/movimentacoes")
    public ResponseEntity<MovimentacaoDTO.Response> registrar(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long processoJudicialId,
            @RequestBody @Valid MovimentacaoDTO.Request request,
            UriComponentsBuilder uriBuilder) {
        var response = service.registrar(processoJudicialId, usuario, request);
        var uri = uriBuilder.path("/api/v1/movimentacoes/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @Operation(summary = "Linha do tempo de um processo judicial")
    @GetMapping("/processos-judiciais/{processoJudicialId}/movimentacoes")
    public ResponseEntity<Page<MovimentacaoDTO.ListResponse>> listarDoProcesso(
            @PathVariable Long processoJudicialId,
            MovimentacaoDTO.Filtro filtro,
            @PageableDefault(size = 20, sort = {"dataMovimentacao", "id"}, direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listarDoProcesso(processoJudicialId, filtro, pageable));
    }

    @Operation(summary = "Lista movimentações de todos os processos",
            description = "Painel de prazos: use prazoDe e prazoAte.")
    @GetMapping("/movimentacoes")
    public ResponseEntity<Page<MovimentacaoDTO.ListResponse>> listar(
            MovimentacaoDTO.Filtro filtro,
            @PageableDefault(size = 20, sort = {"prazoFinal", "id"}, direction = Sort.Direction.ASC)
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(filtro, pageable));
    }

    @GetMapping("/movimentacoes/{id}")
    public ResponseEntity<MovimentacaoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Corrige uma movimentação",
            description = "Quem registrou ou admin.")
    @PutMapping("/movimentacoes/{id}")
    public ResponseEntity<MovimentacaoDTO.Response> corrigir(
            @AuthenticationPrincipal Usuario usuario, @PathVariable Long id,
            @RequestBody @Valid MovimentacaoDTO.Request request) {
        return ResponseEntity.ok(service.corrigir(id, usuario, request));
    }

    @Operation(summary = "Exclui uma movimentação lançada por engano",
            description = "Bloqueada se estiver vinculada a uma demanda.")
    @DeleteMapping("/movimentacoes/{id}")
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal Usuario usuario, @PathVariable Long id) {
        service.excluir(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
