package com.desafio.ms_doenca.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record CriarDoencaRequestDto(
        @NotBlank(message = "Todos os campos são obrigatorios")
        String nomeDoenca,

        @NotBlank(message = "Todos os campos são obrigatorios")
        @Pattern(regexp = "NORMAL|EMERGENCIA", message = "Prioridade deve ser NORMAL ou EMERGENCIA")
        String prioridade,

        List<String> sintomas,

        List<String> examesSugeridos) {
}
