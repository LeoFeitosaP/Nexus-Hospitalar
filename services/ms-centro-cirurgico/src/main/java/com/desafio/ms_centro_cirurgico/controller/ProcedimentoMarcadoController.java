package com.desafio.ms_centro_cirurgico.controller;

import com.desafio.ms_centro_cirurgico.domain.dto.request.MarcarProcedimentoRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ProcedimentoMarcadoResponseDto;
import com.desafio.ms_centro_cirurgico.service.ProcedimentoMarcadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/procedimentos")
public class ProcedimentoMarcadoController {

    private final ProcedimentoMarcadoService procedimentoMarcadoService;

    public ProcedimentoMarcadoController(ProcedimentoMarcadoService procedimentoMarcadoService) {
        this.procedimentoMarcadoService = procedimentoMarcadoService;
    }

    @Operation(
            summary = "Checar conflito de horário",
            description = "Endpoint para checar se há conflito de horário para um procedimento ou paciente. Possui apenas uso interno."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Nenhum conflito de horário encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário encontrado")
    })
    @GetMapping("/checar-conflito")
    public ResponseEntity<Void> checarConflitoHorario(@RequestParam LocalDateTime horarioProcedimento,
                                                      @RequestParam String cpfPaciente,
                                                      @RequestParam String nomeProcedimento) {
        procedimentoMarcadoService.verificarConflitoHorarioProcedimento(nomeProcedimento, horarioProcedimento);
        procedimentoMarcadoService.verificarConflitoHorarioPaciente(cpfPaciente, horarioProcedimento);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Marcar ou remarcar procedimento",
            description = "Endpoint para marcar um novo procedimento ou remarcar um procedimento existente."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Procedimento marcado ou remarcado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Procedimento ou paciente não encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário encontrado")
    })
    @PutMapping("/marcar-e-remarcar")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN')) or (#dto.cpfPaciente == authentication.principal.claims['cpf'])")
    public ResponseEntity<ProcedimentoMarcadoResponseDto> marcarProcedimento(@RequestBody @Valid MarcarProcedimentoRequestDto dto) {
        return ResponseEntity.ok(procedimentoMarcadoService.agendarOuReagendarProcedimentoMarcado(dto));
    }

    @GetMapping("/{idProcedimentoMarcado}")
    @Operation(
            summary = "Buscar procedimento marcado por ID",
            description = "Endpoint para buscar um procedimento marcado pelo seu ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Procedimento marcado encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Procedimento marcado não encontrado")
    })
    public ResponseEntity<ProcedimentoMarcadoResponseDto> buscarProcedimentoMarcadoPorId(@PathVariable UUID idProcedimentoMarcado) {
        return ResponseEntity.ok(procedimentoMarcadoService.buscarProcedimentoMarcadoPorId(idProcedimentoMarcado));
    }
}
