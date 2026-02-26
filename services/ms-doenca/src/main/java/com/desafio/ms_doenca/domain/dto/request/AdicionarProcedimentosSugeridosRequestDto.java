package com.desafio.ms_doenca.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AdicionarProcedimentosSugeridosRequestDto(
        @NotBlank(message = "Todos os campos são obrigatórios")
        String nomeDoenca,

        @NotEmpty(message = "A lista de procedimentos não pode estar vazia")
        List<String> procedimentosSugeridos) {
}
