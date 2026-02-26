package com.desafio.ms_agendamento.controller;

import com.desafio.ms_agendamento.domain.dto.request.paciente.AtualizarPacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.PacienteResponseDto;
import com.desafio.ms_agendamento.service.PacienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pacientes", description = "Endpoints para gerenciamento de pacientes")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final PacienteService service;

    public PacienteController(PacienteService service) {
        this.service = service;
    }

    @Operation(
            summary = "Buscar paciente por CPF",
            description = "Endpoint para buscar um paciente pelo seu CPF. Somente o próprio paciente ou um administrador pode acessar essa informação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paciente encontrado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado")
    })
    @GetMapping("/{cpf}")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN')) or (#cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<PacienteResponseDto> buscarPacientePorCpf(@PathVariable String cpf) {
        return ResponseEntity.ok(service.buscarPacientePorCpf(cpf));
    }

    @Operation(
            summary = "Listar todos os pacientes",
            description = "Endpoint para listar todos os pacientes cadastrados no sistema. Somente administradores podem acessar essa informação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de pacientes retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Nenhum paciente encontrado")
    })
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<PacienteResponseDto>> listarPacientes() {
        return ResponseEntity.ok(service.listarPacientes());
    }

    @Operation(
            summary = "Atualizar dados do paciente",
            description = "Endpoint para atualizar os dados de um paciente existente no sistema. Somente o próprio paciente ou um administrador pode realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dados do paciente atualizados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado")
    })
    @PutMapping("/{cpf}")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN')) or (#cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<PacienteResponseDto> atualizarPaciente(@PathVariable String cpf,
                                                                 @RequestBody @Valid AtualizarPacienteRequestDto dto) {
        return ResponseEntity.ok(service.atualizarPaciente(cpf, dto));
    }

    @Operation(
            summary = "Deletar paciente por CPF",
            description = "Endpoint para deletar um paciente pelo seu CPF. Somente o próprio paciente ou um administrador pode realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Paciente deletado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Paciente não encontrado")
    })
    @DeleteMapping("/{cpf}")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN')) or (#cpf == authentication.principal.claims['preferred_username'])")
    public ResponseEntity<Void> deletarPaciente(@PathVariable String cpf) {
        service.deletarPaciente(cpf);
        return ResponseEntity.noContent().build();
    }
}
