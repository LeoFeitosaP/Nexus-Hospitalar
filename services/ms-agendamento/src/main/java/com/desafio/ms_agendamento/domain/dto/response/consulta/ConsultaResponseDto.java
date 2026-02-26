package com.desafio.ms_agendamento.domain.dto.response.consulta;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConsultaResponseDto(
        @Schema(description = "Mensagem com as informações da consulta agendada", example = "Consulta agendada com sucesso", requiredMode = Schema.RequiredMode.REQUIRED)
        String mensagem,
        @Schema(description = "Código da consulta agendada", example = "c1234567-89ab-cdef-0123-456789abcdef", requiredMode = Schema.RequiredMode.REQUIRED)
        String codigo,
        @Schema(description = "CRM do médico responsavel pela consulta", example = "CRM-123", requiredMode = Schema.RequiredMode.REQUIRED)
        String crm,
        @Schema(description = "Especialidade do médico responsavel pela consulta", example = "Cardiologista", requiredMode = Schema.RequiredMode.REQUIRED)
        String especialidade) {
}
