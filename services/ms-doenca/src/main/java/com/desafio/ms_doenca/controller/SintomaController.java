package com.desafio.ms_doenca.controller;

import com.desafio.ms_doenca.domain.dto.request.CriarSintomaRequestDto;
import com.desafio.ms_doenca.domain.dto.response.SintomaResponseDto;
import com.desafio.ms_doenca.service.SintomaService;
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

@Tag(name = "Sintomas", description = "Endpoints para gerenciamento de sintomas")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/sintomas")
public class SintomaController {

    private final SintomaService sintomaService;

    public SintomaController(SintomaService sintomaService) {
        this.sintomaService = sintomaService;
    }

    @Operation(
            summary = "Criar novo sintoma",
            description = "Endpoint para criar um novo sintoma no sistema. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Sintoma criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Conflito - Sintoma já existente")
    })
    @PostMapping
    public ResponseEntity<SintomaResponseDto> criarSintoma(@RequestBody @Valid CriarSintomaRequestDto dto) {
        return new ResponseEntity<>(sintomaService.criarSintoma(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar todos os sintomas",
            description = "Endpoint para buscar todos os sintomas cadastrados no sistema. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de sintomas retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Nenhum sintoma encontrado")
    })
    @GetMapping
    public ResponseEntity<List<SintomaResponseDto>> buscarTodosSintomas() {
        return ResponseEntity.ok(sintomaService.buscarTodosSintomas());
    }

    @Operation(
            summary = "Buscar sintoma por nome",
            description = "Endpoint para buscar um sintoma pelo seu nome. Somente administradores e médicos podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sintoma encontrado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Sintoma não encontrado")
    })
    @GetMapping("/{nomeSintoma}")
    public ResponseEntity<SintomaResponseDto> buscarSintomaPorNome(@PathVariable String nomeSintoma) {
        return ResponseEntity.ok(sintomaService.buscarSintomaPorNome(nomeSintoma));
    }

    @Operation(
            summary = "Deletar sintoma por nome",
            description = "Endpoint para deletar um sintoma pelo seu nome. Somente administradores podem acessar essa funcionalidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sintoma deletado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Sintoma não encontrado")
    })
    @DeleteMapping("/{nomeSintoma}")
    public ResponseEntity<Void> deletarSintomaPorNome(@PathVariable String nomeSintoma) {
        sintomaService.deletarSintomaPorNome(nomeSintoma);
        return ResponseEntity.noContent().build();
    }
}
