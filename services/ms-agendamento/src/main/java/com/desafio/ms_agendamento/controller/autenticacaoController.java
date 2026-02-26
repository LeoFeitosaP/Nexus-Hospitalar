package com.desafio.ms_agendamento.controller;

import com.desafio.ms_agendamento.domain.dto.request.paciente.LogarPacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.paciente.PacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.LoginPacienteResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.PacienteResponseDto;
import com.desafio.ms_agendamento.service.AutenticacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticação", description = "Endpoints para autenticação de pacientes")
@RestController
@RequestMapping("/api/autenticacao")
public class autenticacaoController {

    private final AutenticacaoService service;

    public autenticacaoController(AutenticacaoService service) {
        this.service = service;
    }

    @Operation(
            summary = "Registrar novo paciente",
            description = "Endpoint para registrar um novo paciente no sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Paciente registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "409", description = "Conflito - CPF ou email já existente")
    })
    @PostMapping("/registrar")
    public ResponseEntity<PacienteResponseDto> registrarPaciente(@RequestBody @Valid PacienteRequestDto dto) {
        return new ResponseEntity<>(service.criarPaciente(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Realizar login de Usuario",
            description = "Endpoint para realizar o login de um usuario existente no sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "404", description = "Usuario não encontrado"),
    })
    @PostMapping("/login")
    public ResponseEntity<LoginPacienteResponseDto> loginPaciente(@RequestBody @Valid LogarPacienteRequestDto dto) {
        return ResponseEntity.ok(service.loginPaciente(dto));
    }
}
