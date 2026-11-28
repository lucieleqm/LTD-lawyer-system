package com.advocacia.estacio.modules.atendimento.processoadministrativo;

import com.advocacia.estacio.modules.atendimento.processoadministrativo.alocacao.AlocacaoEquipeDTO;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Tag(name = "Processo Administrativo")
@RestController
@RequestMapping("/api/v1/processos-administrativos")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ProcessoAdministrativoController {
    private  final ProcessoAdministrativoService service;

    @PreAuthorize("hasAnyRole('ADMIN','SECRETARIO','COORDENADOR','PROFESSOR')")
    @PostMapping
    public ResponseEntity<ProcessoAdministrativoDTO.Response> cadastrar(
            @RequestBody @Valid ProcessoAdministrativoDTO.Request request, UriComponentsBuilder uriBuilder
    ) {
        var response = service.cadastrar(request);
        var uri = uriBuilder.path("/api/v1/processos-administrativos/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @Operation(summary = "Lista processos administrativos com filtros e paginação")
    @GetMapping
    public ResponseEntity<Page<ProcessoAdministrativoDTO.ListResponse>> listar(
            ProcessoAdministrativoDTO.Filtro filtro,
            @PageableDefault(size = 15, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.listar(filtro, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProcessoAdministrativoDTO.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProcessoAdministrativoDTO.Response> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid ProcessoAdministrativoDTO.UpdateRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }


    // ---- ciclo de vida ----

    @Operation(summary = "Inicia o andamento do processo")
    @PatchMapping("/{id}/iniciar-andamento")
    public ResponseEntity<ProcessoAdministrativoDTO.Response> iniciarAndamento(@PathVariable Long id) {
        return ResponseEntity.ok(service.iniciarAndamento(id));
    }

    @Operation(summary = "Encerra o processo",
            description = "Exige motivo. Falha se houver demandas em aberto.")
    @PatchMapping("/{id}/encerrar")
    public ResponseEntity<ProcessoAdministrativoDTO.Response> encerrar(
            @PathVariable Long id,
            @RequestBody @Valid ProcessoAdministrativoDTO.EncerramentoRequest request) {
        return ResponseEntity.ok(service.encerrar(id, request));
    }

    @Operation(summary = "Reabre um processo encerrado")
    @PatchMapping("/{id}/reabrir")
    public ResponseEntity<ProcessoAdministrativoDTO.Response> reabrir(@PathVariable Long id) {
        return ResponseEntity.ok(service.reabrir(id));
    }

    // ---- responsáveis do caso ----

    @Operation(summary = "Lista responsáveis (atuais e histórico) do processo")
    @GetMapping("/{id}/alocacoes")
    public ResponseEntity<List<AlocacaoEquipeDTO.Response>> listarAlocacoes(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarAlocacoes(id));
    }

    @Operation(summary = "Aloca ou troca o professor ou advogado responsável",
            description = "Se já houver responsável vigente no papel, encerra-o e abre o novo, "
                    + "exigindo o motivo da troca. Pode levar as demandas em aberto para o novo responsável.")
    @PostMapping("/{id}/alocacoes")
    public ResponseEntity<AlocacaoEquipeDTO.Response> alocar(
            @PathVariable Long id,
            @RequestBody @Valid AlocacaoEquipeDTO.Request request) {
        return ResponseEntity.status(201).body(service.alocar(id, request));
    }
}
