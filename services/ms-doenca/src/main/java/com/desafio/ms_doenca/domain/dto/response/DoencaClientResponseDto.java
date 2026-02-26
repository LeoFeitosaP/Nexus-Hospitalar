package com.desafio.ms_doenca.domain.dto.response;

import java.util.List;
import java.util.UUID;

public record DoencaClientResponseDto(List<DoencaPrioridadeResponseDto> doencasPossiveis, List<UUID> idsExames) {
}
