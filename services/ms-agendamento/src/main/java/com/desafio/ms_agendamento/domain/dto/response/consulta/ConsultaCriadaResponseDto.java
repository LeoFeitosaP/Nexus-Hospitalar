package com.desafio.ms_agendamento.domain.dto.response.consulta;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record ConsultaCriadaResponseDto(
        @Schema(description = "ID da consulta criada", example = "550e8400-e29b-41d4-a716-446655440000", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID idConsulta,
        @Schema(description = "Nome do médico responsável pela consulta", example = "Dr. Carlos Eduardo", requiredMode = Schema.RequiredMode.REQUIRED)
        String nomeMedico,
        @Schema(description = "CRM do médico responsável pela consulta", example = "12345-SP", requiredMode = Schema.RequiredMode.REQUIRED)
        String crm) {
}
