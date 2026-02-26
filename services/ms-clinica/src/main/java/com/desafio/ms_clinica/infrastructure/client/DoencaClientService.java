package com.desafio.ms_clinica.infrastructure.client;

import com.desafio.ms_clinica.domain.dto.client.DoencaClientResponseDto;
import com.desafio.ms_clinica.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_clinica.infrastructure.exception.model.NotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoencaClientService {

    private final DoencaClient doencaClient;

    @CircuitBreaker(name = "clinicaCircuitBreaker")
    public DoencaClientResponseDto buscarDoencasPorSintomas(List<String> sintomas) {
        try {
            return doencaClient.buscarPorSintomas(sintomas);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Doenças não encontradas para os sintomas informados.");
        } catch (FeignException ex) {
            throw new BadRequestException("Sintomas inválidos fornecidos.");
        }
    }
}
