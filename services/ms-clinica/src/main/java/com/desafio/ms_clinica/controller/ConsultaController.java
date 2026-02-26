package com.desafio.ms_clinica.controller;

import com.desafio.ms_clinica.domain.dto.request.AtenderConsultaCodigoRequestDto;
import com.desafio.ms_clinica.domain.dto.request.AtenderConsultaHorarioRequestDto;
import com.desafio.ms_clinica.domain.dto.request.ProcedimentoSolicitadoMedicoDto;
import com.desafio.ms_clinica.domain.dto.request.RemarcarConsultaRequestDto;
import com.desafio.ms_clinica.domain.dto.response.ConsultaResponseDto;
import com.desafio.ms_clinica.domain.dto.response.DiagnosticoResponseDto;
import com.desafio.ms_clinica.domain.dto.response.ProcedimentoCriadoResponseDto;
import com.desafio.ms_clinica.domain.dto.response.ResponseDto;
import com.desafio.ms_clinica.service.ConsultaService;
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

import java.time.LocalDateTime;
import java.util.UUID;

@Tag(name = "Consultas", description = "Endpoints para gerenciamento de consultas médicas")
@SecurityRequirement(name = "BearerAuth")
@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @Operation(
            summary = "Checar conflito de horário para consulta",
            description = "Endpoint para verificar se há conflito de horário para agendamento de uma consulta médica. Possui apenas uso interno"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verificação realizada com sucesso"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário encontrado")
    })
    @GetMapping("/checar-conflito/{idMedico}")
    public ResponseDto checarConflitoHorario(@RequestParam LocalDateTime horarioConsulta, @RequestParam String cpfPaciente, @PathVariable String idMedico) {
        return consultaService.verificarConflitoHorarioMedicoComId(horarioConsulta, cpfPaciente, UUID.fromString(idMedico));
    }

    @Operation(
            summary = "Checar conflito de horário para consulta sem id do médico",
            description = "Endpoint para verificar se há conflito de horário para agendamento de uma consulta médica, sem o id do médico. Possui apenas uso interno"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verificação realizada com sucesso"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário encontrado")
    })
    @GetMapping("checar-conflito")
    public ResponseDto checarConflitoHorarioSemIdMedico(@RequestParam LocalDateTime horarioConsulta, @RequestParam String cpfPaciente, @RequestParam String especialidadeMedica) {
        return consultaService.verificarConflitoHorarioMedicoSemId(horarioConsulta, cpfPaciente, especialidadeMedica);
    }

    @Operation(
            summary = "Buscar consulta por ID",
            description = "Endpoint para buscar uma consulta médica pelo seu ID. Somente administradores, médicos e o próprio paciente podem acessar essa informação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta encontrada"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    @GetMapping("/{idConsulta}")
    public ResponseEntity<ConsultaResponseDto> buscarConsultaPorId(@PathVariable String idConsulta) {
        return ResponseEntity.ok(consultaService.buscarConsultaPorId(idConsulta));
    }

    @Operation(
            summary = "Remarcar consulta",
            description = "Endpoint para remarcar uma consulta médica existente no sistema. Somente administradores, médicos e o próprio paciente podem realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta remarcada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de horário encontrado")
    })
    @PutMapping("/remarcar")
    public ResponseEntity<ConsultaResponseDto> remarcarConsulta(@RequestBody @Valid RemarcarConsultaRequestDto dto) {
        return ResponseEntity.ok(consultaService.remarcarConsulta(dto));
    }

    @Operation(
            summary = "Cancelar consulta",
            description = "Endpoint para cancelar uma consulta médica existente no sistema. Somente administradores, médicos e o próprio paciente podem realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Consulta cancelada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    @DeleteMapping("/{idConsulta}")
    public ResponseEntity<Void> cancelarConsulta(@PathVariable String idConsulta) {
        consultaService.desmarcarConsulta(idConsulta);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Atender consulta por horário",
            description = "Endpoint para atender uma consulta médica utilizando o horário agendado. Somente administradores e médicos podem realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta atendida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    @PostMapping("/atender-consulta/horario")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICO')")
    public ResponseEntity<DiagnosticoResponseDto> atenderConsultaHorario(@RequestBody @Valid AtenderConsultaHorarioRequestDto dto) {
        return ResponseEntity.ok(consultaService.atenderConsultaHorario(dto));
    }

    @Operation(
            summary = "Atender consulta por código",
            description = "Endpoint para atender uma consulta médica utilizando o código da consulta. Somente administradores e médicos podem realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Consulta atendida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    @PostMapping("/atender-consulta/codigo")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICO')")
    public ResponseEntity<DiagnosticoResponseDto> atenderConsultaCodigo(@RequestBody @Valid AtenderConsultaCodigoRequestDto dto) {
        return ResponseEntity.ok(consultaService.atenderConsultaCodigo(dto));
    }

    @Operation(
            summary = "Solicitar procedimento para consulta",
            description = "Endpoint para solicitar um procedimento médico para uma consulta existente no sistema. Somente administradores e médicos podem realizar essa ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Procedimento solicitado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    @PostMapping("/solicitar-procedimento")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICO')")
    public ResponseEntity<ProcedimentoCriadoResponseDto> solicitarProcedimento(@RequestBody @Valid ProcedimentoSolicitadoMedicoDto dto) {
        return new ResponseEntity<>(consultaService.criarProcedimentoParaConsulta(dto), HttpStatus.CREATED);
    }
}
