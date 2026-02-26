package com.desafio.ms_doenca.service;

import com.desafio.ms_doenca.domain.dto.request.CriarSintomaRequestDto;
import com.desafio.ms_doenca.domain.dto.response.SintomaResponseDto;
import com.desafio.ms_doenca.domain.entity.Sintoma;
import com.desafio.ms_doenca.infrastructure.exception.model.ConflictException;
import com.desafio.ms_doenca.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_doenca.mapper.SintomaMapper;
import com.desafio.ms_doenca.repository.SintomaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SintomaService {

    private final SintomaRepository sintomaRepository;

    public SintomaResponseDto criarSintoma(CriarSintomaRequestDto dto) {
        if(sintomaRepository.findByNomeSintoma(dto.nomeSintoma()) != null) {
            throw new ConflictException("Sintoma ja existe");
        }

        Sintoma novoSintoma = new Sintoma(dto.nomeSintoma());
        Sintoma sintomaSalvo = sintomaRepository.save(novoSintoma);
        return SintomaMapper.converterParaSintomaDto(sintomaSalvo);
    }

    public List<SintomaResponseDto> buscarTodosSintomas() {
        return sintomaRepository.findAll().stream().map(SintomaMapper::converterParaSintomaDto).toList();
    }

    public SintomaResponseDto buscarSintomaPorNome(String nomeSintoma) {
        var sintoma = validarExistenciaSintoma(nomeSintoma);
        return SintomaMapper.converterParaSintomaDto(sintoma);
    }

    public void deletarSintomaPorNome(String nomeSintoma) {
        var sintoma = validarExistenciaSintoma(nomeSintoma);
        sintomaRepository.delete(sintoma);
    }

    private Sintoma validarExistenciaSintoma(String nomeSintoma) {
        var sintoma = sintomaRepository.findByNomeSintoma(nomeSintoma);
        if(sintoma == null) {
            throw new NotFoundException("Sintoma não encontrado.");
        }
        return sintoma;
    }
}
