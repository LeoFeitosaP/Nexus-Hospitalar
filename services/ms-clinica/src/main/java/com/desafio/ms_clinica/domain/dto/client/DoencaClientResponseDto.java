package com.desafio.ms_clinica.domain.dto.client;

import java.util.List;
import java.util.UUID;

public record DoencaClientResponseDto(List<DoencaClientPrioridadeResponseDto> doencasPossiveis, List<UUID> idsExames) {
}

