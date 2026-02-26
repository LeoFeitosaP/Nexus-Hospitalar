package com.desafio.ms_clinica.controller;

import com.desafio.ms_clinica.domain.dto.request.*;
import com.desafio.ms_clinica.domain.dto.response.*;
import com.desafio.ms_clinica.service.MedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Médicos", description = "Endpoints para gerenciamento de médicos")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final MedicoService medicoService;

    public MedicoController(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    @Operation(
            summary = "Registrar novo médico",
            description = "Endpoint para registrar um novo médico no sistema. Somente administradores podem acessar essa funcionalidade. Somente administradores podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Médico registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Conflito - CPF ou email já existente")
    })
    @PostMapping("/registrar")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<MedicoResponseDto> registrarMedico(@RequestBody @Valid RegistrarMedicoRequestDto dto) {
        return new ResponseEntity<>(medicoService.registrarMedico(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar médico por CPF",
            description = "Endpoint para buscar um médico pelo seu CPF. Somente o próprio médico ou um administrador pode acessar essa informação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Médico encontrado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    @GetMapping("/{cpf}")
    @PreAuthorize("(hasAuthority('ROLE_ADMIN')) or (hasAuthority('ROLE_MEDICO') and #cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<MedicoResponseDto> buscarMedicoPorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(medicoService.buscarMedicoPorCpf(cpf));
    }

    @Operation(
            summary = "Listar todos os médicos",
            description = "Endpoint para listar todos os médicos cadastrados no sistema. Somente administradores podem acessar essa informação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de médicos retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum médico encontrado")
    })
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<MedicoResponseDto>> buscarTodosMedicos() {
        return ResponseEntity.ok(medicoService.buscarTodosMedicos());
    }

    @Operation(
            summary = "Listar especialidades dos médicos",
            description = "Endpoint para listar todas as especialidades dos médicos cadastrados no sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de especialidades retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhuma especialidade encontrada")
    })
    @GetMapping("/especialidades")
    public ResponseEntity<List<ResponseDto>> listarEspecialidadesMedicos() {
        return ResponseEntity.ok(medicoService.listarEspecialidades());
    }

    @Operation(
            summary = "Listar médicos por especialidade",
            description = "Endpoint para listar todos os médicos de uma determinada especialidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de médicos retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum médico encontrado para a especialidade informada")
    })
    @GetMapping("/especialidade/{especialidade}")
    public ResponseEntity<List<BuscarMedicosResponseDto>> listarMedicosPorEspecialidade(@PathVariable String especialidade) {
        return ResponseEntity.ok(medicoService.listarMedicosPorEspecialidade(especialidade));
    }

    @Operation(
            summary = "Atualizar especialidade do médico",
            description = "Endpoint para atualizar a especialidade de um médico existente no sistema. Somente o próprio médico ou um administrador pode realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Especialidade do médico atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    @PatchMapping("/atualizar/{cpf}")
    @PreAuthorize("(hasAuthority('ROLE_ADMIN')) or (hasAuthority('ROLE_MEDICO') and #cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<MedicoResponseDto> atualizarEspecialidadeMedico(@PathVariable String cpf,
                                                                          @RequestBody @Valid AtualizarEspecialidadeMedicoRequestDto dto) {
        return ResponseEntity.ok(medicoService.atualizarEspecialidadeMedico(cpf, dto));
    }

    @Operation(
            summary = "Deletar médico por CPF",
            description = "Endpoint para deletar um médico pelo seu CPF. Somente o próprio médico ou um administrador pode realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Médico deletado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    @DeleteMapping("/{cpf}")
    @PreAuthorize("(hasAuthority('ROLE_ADMIN')) or (hasAuthority('ROLE_MEDICO') and #cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<Void> deletarMedico(@PathVariable String cpf) {
        medicoService.deletarMedico(cpf);
        return ResponseEntity.noContent().build();
    }
}
