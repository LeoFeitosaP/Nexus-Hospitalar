package com.desafio.ms_clinica.service;

import com.desafio.ms_clinica.domain.dto.request.AtualizarEspecialidadeMedicoRequestDto;
import com.desafio.ms_clinica.domain.dto.request.RegistrarMedicoRequestDto;
import com.desafio.ms_clinica.domain.dto.response.BuscarMedicosResponseDto;
import com.desafio.ms_clinica.domain.dto.response.MedicoResponseDto;
import com.desafio.ms_clinica.domain.dto.response.ResponseDto;
import com.desafio.ms_clinica.domain.entity.Medico;
import com.desafio.ms_clinica.domain.enums.EspecialidadeEnum;
import com.desafio.ms_clinica.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_clinica.infrastructure.exception.model.ConflictException;
import com.desafio.ms_clinica.infrastructure.exception.model.NotFoundException;
import com.desafio.ms_clinica.mapper.MedicoMapper;
import com.desafio.ms_clinica.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    private String realm;

    public MedicoResponseDto registrarMedico(RegistrarMedicoRequestDto dto) {
        validarEspecialidade(dto.especialidade());
        var medicoExistente = medicoRepository.findByCpf(dto.cpf());
        if (medicoExistente != null) {
            throw new ConflictException("Médico com esse CPF já cadastrado.");
        }

        var medicoRepresentation = new UserRepresentation();
        medicoRepresentation.setUsername(dto.cpf());
        medicoRepresentation.setEmail(dto.email());
        medicoRepresentation.setFirstName(dto.nome());
        medicoRepresentation.setLastName(dto.sobrenome());
        medicoRepresentation.setEmailVerified(true);
        medicoRepresentation.setEnabled(true);

        var senhaRepresentation = new CredentialRepresentation();
        senhaRepresentation.setType(CredentialRepresentation.PASSWORD);
        senhaRepresentation.setValue(dto.senha());
        senhaRepresentation.setTemporary(false);
        medicoRepresentation.setCredentials(List.of(senhaRepresentation));

        var resposta = keycloak.realm(realm).users().create(medicoRepresentation);

        if(resposta.getStatus() != 201) throw new BadRequestException("Erro ao criar usuário no Keycloak");

        String medicoId = CreatedResponseUtil.getCreatedId(resposta);

        try {
            RoleRepresentation role = keycloak.realm(realm).roles().get("ROLE_MEDICO").toRepresentation();
            keycloak.realm(realm).users().get(medicoId).roles().realmLevel().add(List.of(role));

            var medico = MedicoMapper.converterParaMedico(dto);
            medico.setIdMedico(UUID.fromString(medicoId));
            medico.setNome(dto.nome() + " " + dto.sobrenome());

            var medicoSalvo = medicoRepository.save(medico);
            return MedicoMapper.converterParaMedicoDto(medicoSalvo);
        } catch (Exception ex) {
            keycloak.realm(realm).users().get(medicoId).remove();
            throw new BadRequestException("Erro ao atribuir papel ao usuário no Keycloak: " + ex.getMessage());
        }
    }

    public MedicoResponseDto buscarMedicoPorCpf(String cpf) {
        var medico = validarExistenciaMedicoPorCpf(cpf);

        return MedicoMapper.converterParaMedicoDto(medico);
    }

    public List<MedicoResponseDto> buscarTodosMedicos() {
        var medicos = medicoRepository.findAll();
        if(medicos.isEmpty()) throw new NotFoundException("Nenhum médico cadastrado.");

        return medicos.stream().map(MedicoMapper::converterParaMedicoDto).toList();
    }

    public List<BuscarMedicosResponseDto> listarMedicosPorEspecialidade(String especialidade) {
        var especialidadeEnum = EspecialidadeEnum.valueOf(especialidade.toUpperCase());
        var medicos = medicoRepository.findAllByEspecialidade(especialidadeEnum);
        if(medicos.isEmpty()) throw new NotFoundException("Nenhum médico encontrado para a especialidade: " + especialidade);

        return medicos.stream().
                map(medico -> new BuscarMedicosResponseDto(String.valueOf(medico.getIdMedico()),medico.getNome(), medico.getEspecialidade().toString()))
                .toList();
    }

    public List<ResponseDto> listarEspecialidades() {
        var especialidades = Arrays.stream(EspecialidadeEnum.values())
                .map(Enum::toString)
                .map(s-> StringUtils.capitalize(s.toLowerCase()))
                .toList();

        return especialidades.stream()
                .map(ResponseDto::new)
                .toList();
    }

    public MedicoResponseDto atualizarEspecialidadeMedico(String cpf, AtualizarEspecialidadeMedicoRequestDto dto) {
        validarEspecialidade(dto.especialidade());
        var medico = validarExistenciaMedicoPorCpf(cpf);

        medico.setEspecialidade(EspecialidadeEnum.valueOf(dto.especialidade().toUpperCase()));
        medicoRepository.save(medico);

        return MedicoMapper.converterParaMedicoDto(medico);
    }

    public void deletarMedico(String cpf) {
        var medico = validarExistenciaMedicoPorCpf(cpf);
        medicoRepository.delete(medico);
    }

    public Medico validarExistenciaMedicoPorId(UUID idMedico) {
        var medico = medicoRepository.findById(idMedico);
        if (medico.isEmpty()) {
            throw new IllegalArgumentException("Médico não encontrado");
        }
        return medico.get();
    }

    public Medico validarExistenciaMedicoPorCpf(String cpf) {
        var medico = medicoRepository.findByCpf(cpf);
        if (medico == null) {
            throw new IllegalArgumentException("Médico não encontrado");
        }
        return medico;
    }

    private void validarEspecialidade(String especialidade) {
        try {
            EspecialidadeEnum.valueOf(especialidade.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new NotFoundException("Especialidade "+ especialidade + " não encontrada." +
                    " Lista de especialidades válidas: " + listarEspecialidades().stream().map(ResponseDto::mensagem).toList());
        }
    }


}