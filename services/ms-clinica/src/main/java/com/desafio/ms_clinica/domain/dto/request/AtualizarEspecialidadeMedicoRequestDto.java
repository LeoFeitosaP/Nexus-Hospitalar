package com.desafio.ms_clinica.domain.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AtualizarEspecialidadeMedicoRequestDto(
        @NotBlank(message = "Digite a especialidade do médico")
        String especialidade
) {
}
