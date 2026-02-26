package com.desafio.ms_clinica.infrastructure.listener;

import com.desafio.ms_clinica.domain.dto.event.ConsultaCriadaEventDto;
import com.desafio.ms_clinica.domain.dto.event.ConsultaDesmarcadaEventDto;
import com.desafio.ms_clinica.domain.dto.event.ListenerResponseDto;
import com.desafio.ms_clinica.infrastructure.configuration.RabbitMqConfiguration;
import com.desafio.ms_clinica.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_clinica.service.ConsultaService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConsultaListener {

    private final ConsultaService consultaService;

    @RabbitListener(queues = RabbitMqConfiguration.CONSULTA_CRIADA_QUEUE)
    public ListenerResponseDto consultaCriadaListener(ConsultaCriadaEventDto dto) {
        return consultaService.criarConsulta(dto);
    }

    @RabbitListener(queues = RabbitMqConfiguration.CONSULTA_DELETADA_QUEUE)
    public void consultaDeletadaListener(ConsultaDesmarcadaEventDto dto) {
        try {
            consultaService.desmarcarConsulta(dto.idConsulta());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("ID do procedimento inválido: " + dto.idConsulta());
        }
    }

}
