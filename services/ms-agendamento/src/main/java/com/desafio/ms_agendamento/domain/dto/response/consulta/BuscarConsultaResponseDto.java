package com.desafio.ms_agendamento.domain.dto.response.consulta;

import io.swagger.v3.oas.annotations.media.Schema;

public record BuscarConsultaResponseDto(
        @Schema(description = "ID da consulta", example = "c1234567-89ab-cdef-0123-456789abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
        String idConsulta,
        @Schema(description = "Nome do médico", example = "João Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        String nomeMedico,
        @Schema(description = "Nome do paciente", example = "Leonardo Feitosa Peres", requiredMode = Schema.RequiredMode.REQUIRED)
        String nomePaciente,
        @Schema(description = "CPF do paciente", example = "123.456.789-00", requiredMode = Schema.RequiredMode.REQUIRED)
        String cpfPaciente,
        @Schema(description = "Data e hora da consulta no formato HH:mm dd/MM/yyyy", example = "14:30 25/12/2025", requiredMode = Schema.RequiredMode.REQUIRED)
        String dataConsulta) {
}
