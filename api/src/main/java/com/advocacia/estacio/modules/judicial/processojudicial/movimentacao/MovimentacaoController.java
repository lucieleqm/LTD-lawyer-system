package com.advocacia.estacio.modules.judicial.processojudicial.movimentacao;

import com.advocacia.estacio.modules.identidade.usuario.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
}
