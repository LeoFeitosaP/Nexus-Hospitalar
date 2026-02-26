package com.desafio.ms_agendamento.controller;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.consulta.MarcarConsultaEspecialidadeRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.consulta.MarcarConsultaMedicoDto;
import com.desafio.ms_agendamento.domain.dto.request.ProcedimentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.BuscarConsultaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.ConsultaRemarcadaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.ConsultaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoMarcadoResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoResponseDto;
import com.desafio.ms_agendamento.infrastructure.client.ConsultaClient;
import com.desafio.ms_agendamento.service.ConsultaAgendamentoService;
import com.desafio.ms_agendamento.service.ProcedimentoAgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Agendamento", description = "Endpoints para agendamento de procedimentos e consultas")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/cadastro")
public class AgendamentoController {

    private final ProcedimentoAgendamentoService procedimentoAgendamentoService;
    private final ConsultaAgendamentoService consultaAgendamentoService;


    public AgendamentoController(ProcedimentoAgendamentoService agendamentoService, ConsultaAgendamentoService consultaAgendamentoService, ConsultaClient consultaClient) {
        this.procedimentoAgendamentoService = agendamentoService;
        this.consultaAgendamentoService = consultaAgendamentoService;
    }

    @Operation(
            summary = "Agendar um procedimento",
            description = "Endpoint para agendar um procedimento médico para um paciente existente. O paciente deve fornecer seus dados e a data desejada para o procedimento."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Procedimento agendado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Paciente ou procedimento não encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito ao agendar o procedimento")
    })
    @PostMapping("/procedimentos")
    public ResponseEntity<ProcedimentoResponseDto> agendarProcedimento(@RequestBody @Valid ProcedimentoRequestDto dto) {
        return new ResponseEntity<>(procedimentoAgendamentoService.agendarProcedimento(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar procedimento por ID",
            description = "Endpoint para buscar um procedimento existente pelo seu ID. Somente o paciente que agendou o procedimento ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Procedimento encontrado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Procedimento não encontrado")
    })
    @GetMapping("/procedimentos/buscar/{idProcedimento}")
    public ResponseEntity<ProcedimentoMarcadoResponseDto> buscarProcedimentoPorId(@PathVariable String idProcedimento,
                                                                                  @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(procedimentoAgendamentoService.buscarProcedimentoPorId(idProcedimento, jwt));
    }

    @Operation(
            summary = "Remarcar um procedimento",
            description = "Endpoint para remarcar um procedimento existente. Somente o paciente que agendou o procedimento ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Procedimento remarcado com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "403", description = "Acesso negado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou procedimento não encontrado"),
                    @ApiResponse(responseCode = "409", description = "Conflito ao remarcar o procedimento")
            }
    )
    @PutMapping("/procedimentos/marcar-e-remarcar")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICO')) or (#dto.cpfPaciente == authentication.principal.claims['cpf'])")
    public ResponseEntity<ProcedimentoResponseDto> agendarEReagendarProcedimento(@RequestBody @Valid AtualizarAgendamentoRequestDto dto) {
        return ResponseEntity.ok(procedimentoAgendamentoService.agendarEReagendarProcedimento(dto));
    }

    @Operation(
            summary = "Desmarcar um procedimento",
            description = "Endpoint para desmarcar um procedimento existente. Somente o paciente que agendou o procedimento ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "204", description = "Procedimento desmarcado com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "403", description = "Acesso negado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou procedimento não encontrado")
            }
    )
    @DeleteMapping("/procedimentos/desmarcar/{idProcedimento}")
    public ResponseEntity<Void> desmarcarProcedimento(@PathVariable String idProcedimento, @AuthenticationPrincipal Jwt jwt) {
        procedimentoAgendamentoService.desmarcarProcedimento(idProcedimento, jwt);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Agendar uma consulta por especialidade",
            description = "Endpoint para agendar uma consulta com um médico disponível, utilizando a especialidade médica desejada. O paciente deve fornecer seus dados e a data desejada para a consulta."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "201", description = "Consulta agendada com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou médico não encontrado"),
                    @ApiResponse(responseCode = "409", description = "Conflito ao agendar a consulta")
            }
    )
    @PostMapping("/consulta")
    public ResponseEntity<ConsultaResponseDto> agendarConsultaEspecialidade(@RequestBody @Valid MarcarConsultaEspecialidadeRequestDto dto) {
        return new ResponseEntity<>(consultaAgendamentoService.agendarConsultaPorEspecialidade(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Agendar uma consulta por ID do médico",
            description = "Endpoint para agendar uma consulta com um médico específico, utilizando o ID do médico. O paciente deve fornecer seus dados e a data desejada para a consulta."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "201", description = "Consulta agendada com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou médico não encontrado"),
                    @ApiResponse(responseCode = "409", description = "Conflito ao agendar a consulta")
            }
    )
    @PostMapping("/consulta/medico/{idMedico}")
    public ResponseEntity<ConsultaResponseDto> agendarConsultaMedico(@RequestBody @Valid MarcarConsultaMedicoDto dto,
                                                                     @PathVariable String idMedico) {
        return new ResponseEntity<>(consultaAgendamentoService.agendarConsultaPorIdMedico(dto, idMedico), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar consulta por ID",
            description = "Endpoint para buscar uma consulta existente pelo seu ID. Somente o paciente que agendou a consulta ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Consulta encontrada"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "403", description = "Acesso negado"),
                    @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
            }
    )
    @GetMapping("/consulta/buscar/{idConsulta}")
    public ResponseEntity<BuscarConsultaResponseDto> buscarConsultaPorId(@PathVariable String idConsulta,
                                                                         @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(consultaAgendamentoService.buscarConsultaPorId(idConsulta, jwt));
    }

    @Operation(
            summary = "Remarcar uma consulta",
            description = "Endpoint para remarcar uma consulta existente. Somente o paciente que agendou a consulta ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Consulta remarcada com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "403", description = "Acesso negado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou consulta não encontrada"),
                    @ApiResponse(responseCode = "409", description = "Conflito ao remarcar a consulta")
            }
    )
    @PutMapping("/consulta/remarcar")
    @PreAuthorize("(hasAnyAuthority('ROLE_ADMIN', 'ROLE_MEDICO')) or (#dto.cpfPaciente == authentication.principal.claims['cpf'])")
    public ResponseEntity<ConsultaRemarcadaResponseDto> remarcarConsulta(@RequestBody @Valid AtualizarAgendamentoRequestDto dto) {
        return ResponseEntity.ok(consultaAgendamentoService.remarcarConsulta(dto));
    }

    @Operation(
            summary = "Desmarcar uma consulta",
            description = "Endpoint para desmarcar uma consulta existente. Somente o paciente que agendou a consulta ou um administrador/médico podem realizar esta ação."
    )
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "204", description = "Consulta desmarcada com sucesso"),
                    @ApiResponse(responseCode = "400", description = "Requisição inválida"),
                    @ApiResponse(responseCode = "401", description = "Não autorizado"),
                    @ApiResponse(responseCode = "403", description = "Acesso negado"),
                    @ApiResponse(responseCode = "404", description = "Paciente ou consulta não encontrada")
            }
    )
    @DeleteMapping("/consulta/desmarcar/{idConsulta}")
    public ResponseEntity<Void> desmarcarConsulta(@PathVariable String idConsulta, @AuthenticationPrincipal Jwt jwt) {
        consultaAgendamentoService.desmarcarConsulta(idConsulta, jwt);
        return ResponseEntity.noContent().build();
    }
}
