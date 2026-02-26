package com.desafio.ms_agendamento.infrastructure.client;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.consulta.BuscarConsultaResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.ResponseDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@FeignClient(name = "consulta-client", url = "http://app-clinica:8083/api/consultas") //alterar para o nome do container depois
public interface ConsultaClient {

    @GetMapping("/checar-conflito")
    ResponseDto checarConflitoHorario(@RequestParam("horarioConsulta") LocalDateTime horarioConsulta,
                                      @RequestParam("cpfPaciente") String cpfPaciente,
                                      @RequestParam("especialidadeMedica") String especialidadeMedica);

    @GetMapping("/checar-conflito/{idMedico}")
    ResponseDto checarConflitoHorarioMedico(@PathVariable("idMedico") String idMedico,
                                     @RequestParam("horarioConsulta") LocalDateTime horarioConsulta,
                                     @RequestParam("cpfPaciente") String cpfPaciente);

    @PutMapping("/remarcar")
    void remarcarConsulta(@RequestBody @Valid AtualizarAgendamentoRequestDto dto);

    @GetMapping("/{idConsulta}")
    BuscarConsultaResponseDto buscarConsultaPorId(@PathVariable("idConsulta") String idConsulta);
}
