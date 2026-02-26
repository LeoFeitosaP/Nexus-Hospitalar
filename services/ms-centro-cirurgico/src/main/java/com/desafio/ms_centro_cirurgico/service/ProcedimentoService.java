package com.desafio.ms_centro_cirurgico.service;

import com.desafio.ms_centro_cirurgico.domain.dto.request.AtualizarComplexidadeRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.request.ProcedimentoRequestDto;
import com.desafio.ms_centro_cirurgico.domain.dto.response.ProcedimentoResponseDto;
import com.desafio.ms_centro_cirurgico.domain.entity.Procedimento;
import com.desafio.ms_centro_cirurgico.domain.enums.ComplexidadeEnum;
import com.desafio.ms_centro_cirurgico.domain.enums.TipoEnum;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.ConflictException;
import com.desafio.ms_centro_cirurgico.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_centro_cirurgico.mapper.ProcedimentoMapper;
import com.desafio.ms_centro_cirurgico.repository.ProcedimentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProcedimentoService {

    private final ProcedimentoRepository procedimentoRepository;

    public ProcedimentoResponseDto criarProcedimento(ProcedimentoRequestDto dto) {
        if(procedimentoRepository.findByNome(dto.nome()) != null) {
            throw new ConflictException("Procedimento " + dto.nome() + " já existe");
        }

        var procedimentoSalvo = procedimentoRepository.save(ProcedimentoMapper.converterParaProcedimento(dto));
        return ProcedimentoMapper.converterParaDto(procedimentoSalvo);
    }

    public ProcedimentoResponseDto buscarProcedimentoPorNome(String nome) {
        var procedimento = validarExistenciaProcedimento(nome);
        return ProcedimentoMapper.converterParaDto(procedimento);
    }

    public List<ProcedimentoResponseDto> listarProcedimentosPorTipo(String tipo) {
        List<Procedimento> procedimentos = procedimentoRepository.findAllByTipo(TipoEnum.valueOf(tipo.toUpperCase()));
        return converterListaParaDto(procedimentos);
    }

    public List<ProcedimentoResponseDto> listarProcedimentosPorComplexidade(String complexidade) {
        List<Procedimento> procedimentos = procedimentoRepository.findAllByComplexidade(ComplexidadeEnum.valueOf(complexidade.toUpperCase()));
        return converterListaParaDto(procedimentos);
    }

    public List<ProcedimentoResponseDto> listarTodosProcedimentos() {
        List<Procedimento> procedimentos = procedimentoRepository.findAll();
        return converterListaParaDto(procedimentos);
    }

    public ProcedimentoResponseDto atualizarComplexidadeProcedimento(String nome, AtualizarComplexidadeRequestDto dto) {
        var procedimento = validarExistenciaProcedimento(nome);

        try {
            procedimento.setComplexidade(ComplexidadeEnum.valueOf(dto.complexidade().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Complexidade " + dto.complexidade() + " é inválida");
        }

        procedimentoRepository.save(procedimento);
        return ProcedimentoMapper.converterParaDto(procedimento);
    }

    public void deletarProcedimento(String nome) {
        var procedimento = validarExistenciaProcedimento(nome);
        procedimentoRepository.delete(procedimento);
    }

    public List<UUID> buscarIdProcedimentosPorNome(List<String> nomesProcedimento) {
        return nomesProcedimento.stream()
                .map(this::validarExistenciaProcedimento)
                .map(Procedimento::getIdProcedimento)
                .toList();
    }

    public List<String> buscarNomeProcedimentosPorId(List<UUID> idsProcedimento) {
        return idsProcedimento.stream()
                .map(id -> procedimentoRepository.findById(id)
                        .orElseThrow(() -> new NotFoundException("Procedimento com ID " + id + " não encontrado")))
                .map(Procedimento::getNome)
                .toList();
    }

    private Procedimento validarExistenciaProcedimento(String nome) {
        var procedimento = procedimentoRepository.findByNome(nome);
        if(procedimento == null) {
            throw new NotFoundException("Procedimento " + nome + " não encontrado");
        }
        return procedimento;
    }

    private List<ProcedimentoResponseDto> converterListaParaDto(List<Procedimento> procedimentos) {
        return procedimentos.stream()
                .map(ProcedimentoMapper::converterParaDto)
                .toList();
    }
}
