package com.desafio.ms_doenca.infrastructure.client;

import com.desafio.ms_doenca.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_doenca.infrastructure.exception.model.NotFoundException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExamesClientService {

    private final ExamesClient examesClient;

    @CircuitBreaker(name = "doencaCircuitBreaker")
    public List<UUID> buscarIdsExamesSugeridos(List<String> nomesExames) {
        try {
            return examesClient.buscarIdsPorNomes(nomesExames);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Exame não encontrado");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao buscar IDs dos exames");
        }
    }

    @CircuitBreaker(name = "doencaCircuitBreaker")
    public List<String> buscarNomesExamesPorIds(List<UUID> idsExames) {
        try {
            return examesClient.buscarNomesPorIds(idsExames);
        } catch (FeignException.FeignClientException.NotFound ex) {
            throw new NotFoundException("Exame não encontrado");
        } catch (FeignException ex) {
            throw new BadRequestException("Erro ao buscar IDs dos exames");
        }
    }
}
