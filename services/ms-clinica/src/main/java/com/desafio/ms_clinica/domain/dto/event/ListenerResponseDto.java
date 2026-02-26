package com.desafio.ms_clinica.domain.dto.event;

import java.util.UUID;

public record ListenerResponseDto(UUID idConsulta, String nomeMedico, String crm) {
}
