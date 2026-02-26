package com.desafio.ms_doenca.service;

import com.desafio.ms_doenca.domain.dto.request.AdicionarProcedimentosSugeridosRequestDto;
import com.desafio.ms_doenca.domain.dto.request.AdicionarSintomasDoencaRequestDto;
import com.desafio.ms_doenca.domain.dto.request.CriarDoencaRequestDto;
import com.desafio.ms_doenca.domain.dto.response.DoencaClientResponseDto;
import com.desafio.ms_doenca.domain.dto.response.DoencaPrioridadeResponseDto;
import com.desafio.ms_doenca.domain.dto.response.DoencaResponseDto;
import com.desafio.ms_doenca.domain.entity.Doenca;
import com.desafio.ms_doenca.domain.entity.Sintoma;
import com.desafio.ms_doenca.infrastructure.client.ExamesClientService;
import com.desafio.ms_doenca.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_doenca.infrastructure.exception.model.ConflictException;
import com.desafio.ms_doenca.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_doenca.repository.DoencaRepository;
import com.desafio.ms_doenca.repository.SintomaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoencaService {

    private final DoencaRepository doencaRepository;
    private final SintomaRepository sintomaRepository;
    private final ExamesClientService examesClientService;

    public DoencaResponseDto criarDoenca(CriarDoencaRequestDto dto) {
        if(doencaRepository.findByNomeDoenca(dto.nomeDoenca()) != null) {
            throw new ConflictException("Doença " + dto.nomeDoenca() + " já existe");
        }

        var doenca = new Doenca();
        doenca.setNomeDoenca(dto.nomeDoenca());
        doenca.setPrioridade(dto.prioridade());

        List<Sintoma> sintomas = dto.sintomas().stream()
                .map(sintomaRepository::findByNomeSintoma)
                .filter(Objects::nonNull)
                .toList();

        List<UUID> idExamesSugeridos = examesClientService.buscarIdsExamesSugeridos(dto.examesSugeridos());

        doenca.setExamesSugeridosId(idExamesSugeridos);
        doenca.setSintomas(sintomas);
        var doencaSalva = doencaRepository.save(doenca);
        return converterParaDoencaDto(doencaSalva);
    }

    public List<DoencaResponseDto> buscarTodasDoencas() {
        return doencaRepository.findAll().stream()
                .map(this::converterParaDoencaDto)
                .toList();
    }

    public List<DoencaResponseDto> buscarDoencasPorSintomas(List<String> sintomas) {
        List<Sintoma> sintomasEncontrados = buscarSintomasPorNomes(sintomas);
        List<UUID> idsSintomas = extrairIdsSintomas(sintomasEncontrados);

        List<Doenca> doencas = doencaRepository.findDoencasWithAllSintomas(idsSintomas, idsSintomas.size());

        return doencas.stream()
                .map(this::converterParaDoencaDto)
                .toList();
    }

    public DoencaClientResponseDto buscarProcedimentosPorSintomas(List<String> sintomas) {
        List<Sintoma> sintomasEncontrados = buscarSintomasPorNomes(sintomas);
        List<UUID> idsSintomas = extrairIdsSintomas(sintomasEncontrados);

        List<Doenca> doencas = doencaRepository.findDoencasWithAllSintomas(idsSintomas, idsSintomas.size());

        var infoDoencas = doencas.stream()
                .map(doenca -> new DoencaPrioridadeResponseDto(doenca.getNomeDoenca(), doenca.getPrioridade()))
                .toList();

        List<UUID> idsExamesSugeridos = doencas.stream()
                .flatMap(doenca -> doenca.getExamesSugeridosId().stream())
                .distinct()
                .toList();

        return new DoencaClientResponseDto(infoDoencas, idsExamesSugeridos);

    }

    public DoencaResponseDto adicionarSintomaDoenca(AdicionarSintomasDoencaRequestDto dto) {
        var doenca = buscarDoencaPorNome(dto.nomeDoenca());
        List<Sintoma> novosSintomas = buscarSintomasPorNomes(dto.novosSintomas());

        doenca.getSintomas().addAll(novosSintomas);

        var doencaAtualizada = doencaRepository.save(doenca);
        return converterParaDoencaDto(doencaAtualizada);
    }

    public DoencaResponseDto adicionarProcedimentoSugeridoDoenca(AdicionarProcedimentosSugeridosRequestDto dto) {
        var doenca = buscarDoencaPorNome(dto.nomeDoenca());
        List<UUID> idsExamesSugeridos = examesClientService.buscarIdsExamesSugeridos(dto.procedimentosSugeridos());

        doenca.getExamesSugeridosId().addAll(idsExamesSugeridos);

        var doencaAtualizada = doencaRepository.save(doenca);
        return converterParaDoencaDto(doencaAtualizada);
    }


    public DoencaResponseDto atualizarPrioridadeDoenca(String nomeDoenca, String novaPrioridade) {
        var doenca = buscarDoencaPorNome(nomeDoenca);

        doenca.setPrioridade(novaPrioridade);

        var doencaAtualizada = doencaRepository.save(doenca);
        return converterParaDoencaDto(doencaAtualizada);
    }


    public void deletarDoencaPorId(UUID idDoenca) {
        var doenca = doencaRepository.findById(idDoenca)
                .orElseThrow(() -> new NotFoundException("Doença não encontrada"));

        doencaRepository.delete(doenca);
    }

    public Doenca buscarDoencaPorNome(String nomeDoenca) {
        var doenca = doencaRepository.findByNomeDoenca(nomeDoenca);
        if (doenca == null) {
            throw new NotFoundException("Doença " + nomeDoenca + " não encontrada");
        }
        return doenca;
    }

    private List<Sintoma> buscarSintomasPorNomes(List<String> nomesSintomas) {
        if(nomesSintomas.isEmpty()) throw new BadRequestException("Insira pelo menos um sintoma");

        return nomesSintomas.stream()
                .map(sintomaRepository::findByNomeSintoma)
                .toList();
    }

    public List<UUID> extrairIdsSintomas(List<Sintoma> sintomas) {
        return sintomas.stream()
                .map(Sintoma::getIdSintoma)
                .toList();
    }

    private DoencaResponseDto converterParaDoencaDto(Doenca doenca) {
        List<String> nomesExames = Collections.emptyList();

        if (doenca.getExamesSugeridosId() != null && !doenca.getExamesSugeridosId().isEmpty()) {
            try {
                nomesExames = examesClientService.buscarNomesExamesPorIds(doenca.getExamesSugeridosId());
            } catch (FeignException.NotFound e) {
                throw new RuntimeException(e.getMessage());
            }
        }

        return new DoencaResponseDto(
                doenca.getIdDoenca(),
                doenca.getNomeDoenca(),
                doenca.getPrioridade(),
                doenca.getSintomas().stream().map(Sintoma::getNomeSintoma).toList(),
                nomesExames
        );
    }
}
