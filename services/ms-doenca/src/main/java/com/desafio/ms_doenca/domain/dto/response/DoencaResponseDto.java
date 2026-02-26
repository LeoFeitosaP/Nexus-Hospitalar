package com.desafio.ms_doenca.domain.dto.response;

import java.util.List;
import java.util.UUID;

public record DoencaResponseDto(UUID idDoenca, String nomeDoenca, String prioridade, List<String> sintomas, List<String> examesSugeridos) {
}
