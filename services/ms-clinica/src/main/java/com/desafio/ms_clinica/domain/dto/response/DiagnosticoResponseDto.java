package com.desafio.ms_clinica.domain.dto.response;

import com.desafio.ms_clinica.domain.dto.client.DoencaClientPrioridadeResponseDto;

import java.util.List;
import java.util.UUID;

public record DiagnosticoResponseDto(List<DoencaClientPrioridadeResponseDto> possiveisDoencas, List<UUID> idsExamesRecomendados) {
}
