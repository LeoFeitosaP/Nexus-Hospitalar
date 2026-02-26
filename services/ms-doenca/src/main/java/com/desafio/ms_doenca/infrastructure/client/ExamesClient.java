package com.desafio.ms_doenca.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "exames-client", url = "http://app-centro-cirurgico:8082/api/procedimentos/medicos-admin") //alterar para o nome do container depois
public interface ExamesClient {

    @GetMapping("/id/nome")
    List<UUID> buscarIdsPorNomes(@RequestParam("nomesProcedimento") List<String> nomesExames);

    @GetMapping("/nome/id")
    List<String> buscarNomesPorIds(@RequestParam("idsProcedimento") List<UUID> idsExames);
}
