package com.desafio.ms_centro_cirurgico.mapper;

import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoMarcadoEventDto;
import com.desafio.ms_centro_cirurgico.domain.entity.ProcedimentoMarcado;

public class ProcedimentoMarcadoMapper {

    public static ProcedimentoMarcado converterParaProcedimentoMarcado(ProcedimentoMarcadoEventDto dto) {
        return new ProcedimentoMarcado(
                dto.nomePaciente(),
                dto.cpfPaciente(),
                dto.horarioProcedimento()
        );
    }

}
