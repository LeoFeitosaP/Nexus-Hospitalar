package com.desafio.ms_doenca.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AdicionarSintomasDoencaRequestDto(
        @NotBlank(message = "Todos os campos são obrigatórios")
        String nomeDoenca,

        @NotEmpty(message = "Insira ao menos um sintoma")
        List<String> novosSintomas) {
}
