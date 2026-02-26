package com.desafio.ms_clinica.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDateTime;
import java.util.List;

public record AtenderConsultaHorarioRequestDto(
        @NotBlank(message = "Todos os campos são obrigatórios")
        @CPF(message = "insira um CPF válido")
        String cpfPaciente,

        @NotNull(message = "Todos os campos devem ser preenchidos")
        @JsonFormat(pattern = "HH:mm dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "America/Sao_Paulo")
        @FutureOrPresent(message = "A data deve ser atual ou futura")
        LocalDateTime horarioConsulta,

        @NotEmpty(message = "Insira ao menos um sintoma")
        List<String> sintomas) {
}
