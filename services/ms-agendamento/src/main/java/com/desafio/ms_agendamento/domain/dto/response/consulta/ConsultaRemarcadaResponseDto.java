package com.desafio.ms_agendamento.domain.dto.response.consulta;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConsultaRemarcadaResponseDto(
        @Schema(description = "Mensagem informando o status da remarcação da consulta", example = "Consulta remarcada com sucesso", requiredMode = Schema.RequiredMode.REQUIRED)
        String mensagem,
        @Schema(description = "Código da consulta remarcada", example = "c1234567-89ab-cdef-0123-456789abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
        String codigoConsulta) {
}
