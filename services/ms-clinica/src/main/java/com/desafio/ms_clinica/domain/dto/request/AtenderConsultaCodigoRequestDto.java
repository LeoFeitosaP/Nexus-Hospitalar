package com.desafio.ms_clinica.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

import java.util.List;
import java.util.UUID;

public record AtenderConsultaCodigoRequestDto(
        @NotBlank(message = "Todos os campos são obrigatórios")
        @CPF(message = "Insira um CPF válido")
        String cpfPaciente,

        @NotNull(message = "Todos os campos são obrigatórios")
        UUID codigoConsulta,

        @NotEmpty(message = "É necessário informar ao menos um sintoma")
        List<String> sintomas) {
}
