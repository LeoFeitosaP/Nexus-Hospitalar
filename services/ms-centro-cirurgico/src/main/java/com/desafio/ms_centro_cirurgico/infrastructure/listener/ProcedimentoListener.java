package com.desafio.ms_centro_cirurgico.infrastructure.listener;

import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoMarcadoEventDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ListenerProcedimentoResponseDto;
import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoCriadoPorMedicoEventDto;
import com.desafio.ms_centro_cirurgico.domain.dto.event.ProcedimentoDesmarcadoEventDto;
import com.desafio.ms_centro_cirurgico.infrastructure.configuration.RabbitMqConfiguration;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_centro_cirurgico.repository.ProcedimentoMarcadoRepository;
import com.desafio.ms_centro_cirurgico.service.ProcedimentoMarcadoService;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProcedimentoListener {

    private final ProcedimentoMarcadoService procedimentoMarcadoService;
    private final ProcedimentoMarcadoRepository procedimentoMarcadoRepository;

    public ProcedimentoListener(ProcedimentoMarcadoService procedimentoMarcadoService, ProcedimentoMarcadoRepository procedimentoMarcadoRepository) {
        this.procedimentoMarcadoService = procedimentoMarcadoService;
        this.procedimentoMarcadoRepository = procedimentoMarcadoRepository;
    }


    @RabbitListener(queues = RabbitMqConfiguration.PROCEDIMENTO_CRIADO_QUEUE)
    public ListenerProcedimentoResponseDto procedimentoCriadoListener(ProcedimentoMarcadoEventDto dto) {
        var procedimentoMarcado = procedimentoMarcadoService.salvarProcedimentoMarcado(dto);
        return new ListenerProcedimentoResponseDto(procedimentoMarcado.getIdProcedimentoMarcado());
    }

    @RabbitListener(queues = RabbitMqConfiguration.PROCEDIMENTO_DELETADO_QUEUE)
    @Transactional
    public void procedimentoDeletadoListener(ProcedimentoDesmarcadoEventDto dto) {
        try {
            procedimentoMarcadoRepository.deleteById(UUID.fromString(dto.idProcedimento()));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("ID do procedimento inválido: " + dto.idProcedimento());
        }
    }

    @RabbitListener(queues = RabbitMqConfiguration.PROCEDIMENTO_CRIADO_MEDICO_QUEUE)
    public ListenerProcedimentoResponseDto procedimentoCriadoPorMedicoListener(ProcedimentoCriadoPorMedicoEventDto dto) {
        var id = procedimentoMarcadoService.salvarProcedimentoSolicitadoPorMedico(dto);
        return new ListenerProcedimentoResponseDto(id);
    }
}
