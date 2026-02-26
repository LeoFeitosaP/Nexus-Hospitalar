package com.desafio.ms_clinica.infrastructure.client;

import com.desafio.ms_clinica.domain.dto.client.DoencaClientResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "doenca-client", url = "http://app-doenca:8084/api/doencas") //alterar para o nome do container depois
public interface DoencaClient {

    @GetMapping("/sintomas/procedimentos/id")
    DoencaClientResponseDto buscarPorSintomas(@RequestParam List<String> sintomas);
}
