package com.desafio.ms_doenca.controller;

import com.desafio.ms_doenca.domain.dto.request.AdicionarProcedimentosSugeridosRequestDto;
import com.desafio.ms_doenca.domain.dto.request.AdicionarSintomasDoencaRequestDto;
import com.desafio.ms_doenca.domain.dto.request.CriarDoencaRequestDto;
import com.desafio.ms_doenca.domain.dto.response.DoencaClientResponseDto;
import com.desafio.ms_doenca.domain.dto.response.DoencaResponseDto;
import com.desafio.ms_doenca.service.DoencaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Doenças", description = "Endpoints para gerenciamento de doenças")
@SecurityRequirement(name = "BearerAuth")
@RestController
@RequestMapping("/api/doencas")
public class DoencaController {

    private final DoencaService doencaService;

    public DoencaController(DoencaService doencaService) {
        this.doencaService = doencaService;
    }

    @Operation(
            summary = "Criar nova doença",
            description = "Endpoint para criar uma nova doença no sistema. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Doença criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Conflito - Doença já existente")
    })
    @PostMapping
    public ResponseEntity<DoencaResponseDto> criarDoenca(@RequestBody @Valid CriarDoencaRequestDto dto) {
        return new ResponseEntity<>(doencaService.criarDoenca(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar todas as doenças",
            description = "Endpoint para buscar todas as doenças cadastradas no sistema. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de doenças retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Nenhuma doença encontrada")
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<DoencaResponseDto>> buscarTodasDoencas() {
        return ResponseEntity.ok(doencaService.buscarTodasDoencas());
    }

    @Operation(
            summary = "Buscar doenças por sintomas",
            description = "Endpoint para buscar doenças com base em uma lista de sintomas fornecida. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de doenças retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Nenhuma doença encontrada para os sintomas fornecidos")
    })
    @GetMapping("/sintomas")
    public ResponseEntity<List<DoencaResponseDto>> buscarPorSintomas(@RequestParam List<String> sintomas) {
        return ResponseEntity.ok(doencaService.buscarDoencasPorSintomas(sintomas));
    }

    @Operation(
            summary = "Adicionar sintomas a uma doença",
            description = "Endpoint para adicionar sintomas a uma doença existente. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sintomas adicionados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Doença não encontrada")
    })
    @PatchMapping("/sintomas")
    public ResponseEntity<DoencaResponseDto> adicionarSintomaDoenca(@RequestBody @Valid AdicionarSintomasDoencaRequestDto dto) {
        return ResponseEntity.ok(doencaService.adicionarSintomaDoenca(dto));
    }

    @Operation(
            summary = "Adicionar exames a uma doença",
            description = "Endpoint para adicionar exames a uma doença existente. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Exames adicionados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Doença não encontrada")
    })
    @PatchMapping("/exames")
    public ResponseEntity<DoencaResponseDto> adicionarExameDoenca(@RequestBody @Valid AdicionarProcedimentosSugeridosRequestDto dto) {
        return ResponseEntity.ok(doencaService.adicionarProcedimentoSugeridoDoenca(dto));
    }

    @Operation(
            summary = "Atualizar prioridade de uma doença",
            description = "Endpoint para atualizar a prioridade de uma doença existente. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Prioridade atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Doença não encontrada")
    })
    @PatchMapping("/prioridade")
    public ResponseEntity<DoencaResponseDto> atualizarPrioridadeDoenca(@RequestParam String nomeDoenca, @RequestParam String novaPrioridade) {
        DoencaResponseDto doencaAtualizada = doencaService.atualizarPrioridadeDoenca(nomeDoenca, novaPrioridade);
        return ResponseEntity.ok(doencaAtualizada);
    }

    @Operation(
            summary = "Deletar doença por ID",
            description = "Endpoint para deletar uma doença pelo seu ID. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Doença deletada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Doença não encontrada")
    })
    @DeleteMapping("/{idDoenca}")
    public ResponseEntity<Void> deletarDoencaPorId(@PathVariable UUID idDoenca) {
        doencaService.deletarDoencaPorId(idDoenca);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar procedimentos por sintomas",
            description = "Endpoint para buscar procedimentos médicos sugeridos com base em uma lista de sintomas fornecida. Possui apenas uso interno"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Procedimentos retornados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado para os sintomas fornecidos")
    })
    @GetMapping("/sintomas/procedimentos/id")
    public ResponseEntity<DoencaClientResponseDto> buscarProcedimentosPorSintomas(@RequestParam List<String> sintomas) {
        return ResponseEntity.ok(doencaService.buscarProcedimentosPorSintomas(sintomas));
    }

}
