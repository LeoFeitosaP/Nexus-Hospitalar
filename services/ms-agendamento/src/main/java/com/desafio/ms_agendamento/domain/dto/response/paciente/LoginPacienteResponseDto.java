package com.desafio.ms_agendamento.domain.dto.response.paciente;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginPacienteResponseDto(
        @Schema(description = "Token JWT para autenticação do paciente", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", requiredMode = Schema.RequiredMode.REQUIRED)
        String token,
        @Schema(description = "Tempo de validade do token em minutos (5 minutos)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer tempoValidade) {
}
