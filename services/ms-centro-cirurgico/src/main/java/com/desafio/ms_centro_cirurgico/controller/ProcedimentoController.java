package com.desafio.ms_centro_cirurgico.controller;

import com.desafio.ms_centro_cirurgico.domain.dto.request.AtualizarComplexidadeRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.request.ProcedimentoRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ProcedimentoResponseDto;
import com.desafio.ms_centro_cirurgico.service.ProcedimentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Procedimentos", description = "Endpoints para gerenciamento de procedimentos médicos")
@SecurityRequirement(name = "BearerAuth")
@RestController
@RequestMapping("/api/procedimentos/medicos-admin")
public class ProcedimentoController {

    private final ProcedimentoService procedimentoService;

    public ProcedimentoController(ProcedimentoService procedimentoService) {
        this.procedimentoService = procedimentoService;
    }

    @Operation(
            summary = "Criar novo procedimento",
            description = "Endpoint para criar um novo procedimento médico. Somente usuários com as funções de médico ou administrador podem acessar esse endpoint."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Procedimento criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Conflito - Procedimento já existente")
    })
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEDICO', 'ROLE_ADMIN')")
    public ResponseEntity<ProcedimentoResponseDto> criarProcedimento(@RequestBody @Valid ProcedimentoRequestDto dto) {
        return new ResponseEntity<>(procedimentoService.criarProcedimento(dto), HttpStatus.CREATED);
    }

    @Operation(
            summary = "Buscar procedimento por nome",
            description = "Endpoint para buscar um procedimento médico pelo seu nome."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Procedimento encontrado"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Procedimento não encontrado")
    })
    @GetMapping("/{nome}")
    public ResponseEntity<ProcedimentoResponseDto> buscarProcedimentoPorNome(@PathVariable String nome) {
        return ResponseEntity.ok(procedimentoService.buscarProcedimentoPorNome(nome));
    }

    @Operation(
            summary = "Listar procedimentos por tipo",
            description = "Endpoint para listar procedimentos filtrados por tipo."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de procedimentos retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado para o tipo especificado")
    })
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<ProcedimentoResponseDto>> listarProcedimentosPorTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(procedimentoService.listarProcedimentosPorTipo(tipo));
    }

    @Operation(
            summary = "Listar procedimentos por complexidade",
            description = "Endpoint para listar procedimentos filtrados por complexidade."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de procedimentos retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado para a complexidade especificada")
    })
    @GetMapping("/complexidade/{complexidade}")
    public ResponseEntity<List<ProcedimentoResponseDto>> listarProcedimentosPorComplexidade(@PathVariable String complexidade) {
        return ResponseEntity.ok(procedimentoService.listarProcedimentosPorComplexidade(complexidade));
    }

    @Operation(
            summary = "Listar todos os procedimentos",
            description = "Endpoint para listar todos os procedimentoscadastrados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de procedimentos retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado")
    })
    @GetMapping
    public ResponseEntity<List<ProcedimentoResponseDto>> listarTodosProcedimentos() {
        return ResponseEntity.ok(procedimentoService.listarTodosProcedimentos());
    }

    @Operation(
            summary = "Atualizar complexidade do procedimento",
            description = "Endpoint para atualizar a complexidade de um procedimento médico existente. Somente usuários com as funções de médico ou administrador podem acessar esse endpoint."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Complexidade do procedimento atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Procedimento não encontrado")
    })
    @PatchMapping("/atualizar/{nome}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEDICO', 'ROLE_ADMIN')")
    public ResponseEntity<ProcedimentoResponseDto> atualizarComplexidadeProcedimento(@PathVariable String nome,
                                                                                     @RequestBody @Valid AtualizarComplexidadeRequestDto dto) {
        return ResponseEntity.ok(procedimentoService.atualizarComplexidadeProcedimento(nome, dto));
    }

    @Operation(
            summary = "Deletar procedimento por nome",
            description = "Endpoint para deletar um procedimento médico pelo seu nome. Somente usuários com as funções de médico ou administrador podem acessar esse endpoint."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Procedimento deletado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Procedimento não encontrado")
    })
    @DeleteMapping("/{nome}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEDICO', 'ROLE_ADMIN')")
    public ResponseEntity<Void> deletarProcedimento(@PathVariable String nome) {
        procedimentoService.deletarProcedimento(nome);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Buscar IDs de procedimentos por nomes",
            description = "Endpoint para buscar os IDs de procedimentos médicos com base em uma lista de nomes. Possui apenas uso interno."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "IDs dos procedimentos retornados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado para os nomes especificados")
    })
    @GetMapping("/id/nome")
    public ResponseEntity<List<UUID>> buscarIdProcedimentosPorNome(@RequestParam List<String> nomesProcedimento) {
        return ResponseEntity.ok(procedimentoService.buscarIdProcedimentosPorNome(nomesProcedimento));
    }

    @Operation(
            summary = "Buscar nomes de procedimentos por IDs",
            description = "Endpoint para buscar os nomes de procedimentos médicos com base em uma lista de IDs. Possui apenas uso interno."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Nomes dos procedimentos retornados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida"),
            @ApiResponse(responseCode = "404", description = "Nenhum procedimento encontrado para os IDs especificados")
    })
    @GetMapping("/nome/id")
    public ResponseEntity<List<String>> buscarNomeProcedimentosPorId(@RequestParam List<UUID> idsProcedimento) {
        return ResponseEntity.ok(procedimentoService.buscarNomeProcedimentosPorId(idsProcedimento));
    }
}
