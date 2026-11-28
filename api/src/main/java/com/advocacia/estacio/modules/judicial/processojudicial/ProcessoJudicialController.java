package com.advocacia.estacio.modules.judicial.processojudicial;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Regras só de perfil nas anotações; vínculo com o caso (quem pode ver ou alterar este
 * processo) fica para o componente de autorização, como nos demais módulos.
 */
@RestController
@RequestMapping("api/v1/processos-judiciais")
@RequiredArgsConstructor
public class ProcessoJudicialController {

    private static final String CADASTRAR_E_EDITAR =
            "hasAnyRole('ADMIN','COORDENADOR_DO_CURSO','PROFESSOR','ADVOGADO')";

    private final ProcessoJudicialService service;

    @Operation(summary = "Cadastra um processo que já existia",
            description = "Para petição inicial, o processo é criado ao protocolar a demanda.")
    @PreAuthorize(CADASTRAR_E_EDITAR)
    @PostMapping
    public ResponseEntity<ProcessoJudicialDTO.Response> cadastrar(
            @RequestBody @Valid ProcessoJudicialDTO.CreateRequest req, UriComponentsBuilder uriBuilder) {
        var response = service.cadastrar(req);
        var uri = uriBuilder.path("/api/v1/processos-judiciais/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @Operation(summary = "Lista processos judiciais com filtros e paginação",
            description = "Use processoAdministrativoId para os processos de um caso.")
    @GetMapping
    public ResponseEntity<Page<ProcessoJudicialDTO.ListResponse>> listar(
            ProcessoJudicialDTO.Filtro filtro,
            @PageableDefault(size = 15, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(service.listar(filtro, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProcessoJudicialDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Atualiza dados processuais e partes",
            description = "Partes omitidas mantêm as atuais; partes enviadas substituem todas.")
    @PreAuthorize(CADASTRAR_E_EDITAR)
    @PutMapping("/{id}")
    public ResponseEntity<ProcessoJudicialDTO.Response> atualizar(
            @PathVariable Long id, @RequestBody @Valid ProcessoJudicialDTO.UpdateRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Altera a situação do processo no tribunal")
    @PreAuthorize(CADASTRAR_E_EDITAR)
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProcessoJudicialDTO.Response> alterarStatus(
            @PathVariable Long id, @RequestBody @Valid ProcessoJudicialDTO.StatusRequest request) {
        return ResponseEntity.ok(service.alterarStatus(id, request));
    }
}
