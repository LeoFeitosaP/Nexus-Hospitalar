package com.desafio.ms_clinica.mapper;

import com.desafio.ms_clinica.domain.dto.event.ConsultaCriadaEventDto;
import com.desafio.ms_clinica.domain.dto.response.ConsultaResponseDto;
import com.desafio.ms_clinica.domain.entity.Consulta;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

public class ConsultasMapper {

    public static Consulta converterParaConsultas(ConsultaCriadaEventDto dto) {
        return new Consulta(
                dto.nomePaciente(),
                dto.cpfPaciente(),
                dto.horarioConsulta(),
                UUID.fromString(dto.idMedico())
        );
    }

    public static ConsultaResponseDto converterParaConsultasResponseDto(Consulta consulta, String nomeMedico) {
        var dataConsultaFormatada = formatarDataHora(consulta.getHorarioConsulta());

        return new ConsultaResponseDto(
                consulta.getIdConsulta().toString(),
                nomeMedico,
                consulta.getNomePaciente(),
                consulta.getCpfPaciente(),
                dataConsultaFormatada
        );
    }

    private static String formatarDataHora(LocalDateTime dataHora) {
        var formatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy", Locale.forLanguageTag("pt-BR"));
        return dataHora.format(formatter);
    }
}
