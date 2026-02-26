package com.desafio.ms_agendamento.infrastructure.client;

import com.desafio.ms_agendamento.domain.dto.request.AtualizarAgendamentoRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.procedimento.ProcedimentoMarcadoResponseDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@FeignClient(name = "procedimento-client", url = "http://app-centro-cirurgico:8082/api/procedimentos") //alterar para o nome do container depois
public interface ProcedimentoClient {

    @GetMapping("/checar-conflito")
    void checarConflitoHorario(@RequestParam("horarioProcedimento") LocalDateTime horarioProcedimento,
                               @RequestParam("cpfPaciente") String cpfPaciente,
                               @RequestParam("nomeProcedimento") String nomeProcedimento);

    @PutMapping("/marcar-e-remarcar")
    void marcarEReagendarProcedimento(@RequestBody @Valid AtualizarAgendamentoRequestDto dto);

    @GetMapping("/{idProcedimento}")
    ProcedimentoMarcadoResponseDto buscarProcedimentoMarcadoPorId(@PathVariable("idProcedimento") String idProcedimento);
}
