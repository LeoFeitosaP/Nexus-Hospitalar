package com.desafio.ms_agendamento.domain.dto.response.paciente;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record PacienteResponseDto(
        @Schema(description = "ID do paciente", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID id,
        @Schema(description = "Nome do paciente", example = "Leonardo Feitosa Peres", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "Email do paciente", example = "leonardo@gmail.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email) {
}
