package com.desafio.ms_doenca.domain.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CriarSintomaRequestDto(

        @NotBlank(message = "O nome do sintoma não pode ser vazio")
        String nomeSintoma
) {
}
