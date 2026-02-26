package com.desafio.ms_doenca.mapper;

import com.desafio.ms_doenca.domain.dto.response.SintomaResponseDto;
import com.desafio.ms_doenca.domain.entity.Doenca;
import com.desafio.ms_doenca.domain.entity.Sintoma;

import java.util.Collections;
import java.util.Optional;

public class SintomaMapper {

    public static SintomaResponseDto converterParaSintomaDto(Sintoma sintoma) {
        return new SintomaResponseDto(
                sintoma.getIdSintoma(),
                sintoma.getNomeSintoma(),
                Optional.ofNullable(sintoma.getDoencas())
                        .orElse(Collections.emptyList())
                        .stream()
                        .map(Doenca::getNomeDoenca)
                        .toList()
        );
    }
}
