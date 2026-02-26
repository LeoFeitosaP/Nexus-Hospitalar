package com.desafio.ms_agendamento.infrastructure.client;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.BuscarConsultaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.ResponseDto;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_agendamento.infrastructure.exception.model.ConflictException;
import com.desafio.ms_agendamento.infrastructure.exception.model.NotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ConsultaClientService {

    private final ConsultaClient consultaClient;

    @CircuitBreaker(name = "agendamentoCircuitBreaker")
    public ResponseDto validarConflitoHorarioEspecialidade(LocalDateTime horarioConsulta, String cpfPaciente, String especialidadeMedica) {
        try {
            return consultaClient.checarConflitoHorario(horarioConsulta, cpfPaciente, especialidadeMedica);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Médico não encontrado para a especialidade informada.");
        } catch (FeignException.FeignClientException.Conflict ex) {
            throw new ConflictException("Horário não disponível para a especialidade informada.");
        } catch (FeignException.FeignClientException.NotAcceptable ex) {
            throw new ConflictException("Já existe uma consulta agendada para o paciente nesse horário.");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao validar conflito de horário da especialidade");
        }
    }

    @CircuitBreaker(name = "agendamentoCircuitBreaker")
    public ResponseDto validarConflitoHorarioMedico(LocalDateTime horarioConsulta, String cpfPaciente, String idMedico) {
        try {
            return consultaClient.checarConflitoHorarioMedico(idMedico, horarioConsulta, cpfPaciente);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Médico não encontrado para o ID informado.");
        } catch (FeignException.FeignClientException.Conflict ex) {
            throw new ConflictException("Horário não disponível para o médico informado.");
        } catch (FeignException.FeignClientException.NotAcceptable ex) {
            throw new ConflictException("Já existe uma consulta agendada para o paciente nesse horário.");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao validar conflito de horário do médico");
        }
    }

    @CircuitBreaker(name = "agendamentoCircuitBreaker")
    public void remarcarConsulta(AtualizarAgendamentoRequestDto dto) {
        try {
            consultaClient.remarcarConsulta(dto);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Consulta não encontrada para o código informado.");
        } catch (FeignException.FeignClientException.Conflict ex) {
            throw new ConflictException("Já existe uma consulta agendada para o paciente nesse horário.");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao remarcar a consulta");
        }
    }

    @CircuitBreaker(name = "agendamentoCircuitBreaker")
    public BuscarConsultaResponseDto buscarConsultaPorId(String idConsulta) {
        try {
            return consultaClient.buscarConsultaPorId(idConsulta);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Consulta não encontrada para o código informado.");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao buscar a consulta");
        }
    }
}
