package com.desafio.ms_agendamento.domain.dto.request.paciente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LogarPacienteRequestDto(
        @Schema(description = "CPF do paciente", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos são obrigatórios")
        String cpf,

        @Schema(description = "Senha do paciente", example = "senhaSegura123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Todos os campos são obrigatórios")
        String senha
) {
}
