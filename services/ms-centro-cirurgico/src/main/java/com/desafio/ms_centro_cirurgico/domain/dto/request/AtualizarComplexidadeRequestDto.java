package com.desafio.ms_centro_cirurgico.domain.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AtualizarComplexidadeRequestDto(
        @Schema(description = "Complexidade do procedimento", example = "MEDIA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O campo deve ser preenchido")
        @Pattern(regexp = "BAIXA|MEDIA|ALTA", message = "Complexidade deve ser BAIXA, MEDIA ou ALTA")
        String complexidade
) {
}
