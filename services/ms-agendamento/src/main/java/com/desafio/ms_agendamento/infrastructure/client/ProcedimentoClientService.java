package com.desafio.ms_agendamento.infrastructure.client;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoMarcadoResponseDto;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_agendamento.infrastructure.exception.model.ConflictException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ProcedimentoClientService {

    private final ProcedimentoClient procedimentoClient;

    @CircuitBreaker(name = "procedimentoCircuitBreaker")
    public void checarDisponibilidadeProcedimento(String cpfPaciente, LocalDateTime horarioProcedimento, String nomeProcedimento) {
        try {
            procedimentoClient.checarConflitoHorario(horarioProcedimento, cpfPaciente, nomeProcedimento);
        } catch (FeignException.FeignClientException.Conflict ex) {
            throw new ConflictException("Já existe um procedimento agendado para esse paciente nesse horário.");
        } catch (FeignException.FeignClientException.NotAcceptable ex) {
            throw new ConflictException("Já existe um procedimento agendado para esse horário.");
        } catch (FeignException.FeignClientException.BadRequest ex) {
            throw new BadRequestException(ex.getMessage());
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao agendar o procedimento, tente novamente");
        }
    }

    @CircuitBreaker(name = "procedimentoCircuitBreaker")
    public void marcarERemarcarProcedimento(AtualizarAgendamentoRequestDto dto) {
        try {
            procedimentoClient.marcarEReagendarProcedimento(dto);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new BadRequestException("Procedimento não encontrado para o código informado.");
        } catch (FeignException ex) {
            throw new BadRequestException(ex.getMessage());
        }
    }

    @CircuitBreaker(name = "procedimentoCircuitBreaker")
    public ProcedimentoMarcadoResponseDto buscarProcedimentoPorId(String idProcedimento) {
        try {
            return procedimentoClient.buscarProcedimentoMarcadoPorId(idProcedimento);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new BadRequestException("Procedimento não encontrado para o código informado.");
        } catch (FeignException ex) {
            throw new BadRequestException(ex.getMessage());
        }
    }
}
