package com.desafio.ms_agendamento.service;

import com.desafio.ms_agendamento.domain.dto.request.paciente.LogarPacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.request.paciente.PacienteRequestDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.LoginPacienteResponseDto;
import com.desafio.ms_agendamento.domain.dto.response.paciente.PacienteResponseDto;
import com.desafio.ms_agendamento.infrastructure.exception.model.BadRequestException;
import com.desafio.ms_agendamento.infrastructure.exception.model.ConflictException;
import com.desafio.ms_agendamento.mapper.PacienteMapper;
import com.desafio.ms_agendamento.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    private final PacienteRepository pacienteRepository;
    private final Keycloak keycloak;
    private final NotificacaoService notificacaoService;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    public PacienteResponseDto criarPaciente(PacienteRequestDto dto) {
        if(pacienteRepository.findByCpf(dto.cpf()) != null) {
            throw new ConflictException("Paciente já existe");
        }

        var pacienteRepresentation = new UserRepresentation();
        pacienteRepresentation.setUsername(dto.cpf());
        pacienteRepresentation.setEmail(dto.email());
        pacienteRepresentation.setFirstName(dto.nome());
        pacienteRepresentation.setLastName(dto.sobrenome());
        pacienteRepresentation.setEmailVerified(true);
        pacienteRepresentation.setEnabled(true);

        var senhaRepresentation = new CredentialRepresentation();
        senhaRepresentation.setType(CredentialRepresentation.PASSWORD);
        senhaRepresentation.setValue(dto.senha());
        senhaRepresentation.setTemporary(false);
        pacienteRepresentation.setCredentials(List.of(senhaRepresentation));

        var resposta = keycloak.realm(realm).users().create(pacienteRepresentation);

        if(resposta.getStatus() != 201) throw new BadRequestException("Erro ao criar usuário no Keycloak");

        String pacienteId = CreatedResponseUtil.getCreatedId(resposta);

        try {
            RoleRepresentation role = keycloak.realm(realm).roles().get("ROLE_PACIENTE").toRepresentation();
            keycloak.realm(realm).users().get(pacienteId).roles().realmLevel().add(List.of(role));

            var paciente = PacienteMapper.converterParaPaciente(dto);
            paciente.setIdPaciente(UUID.fromString(pacienteId));
            paciente.setNome(dto.nome() + " " + dto.sobrenome());

            var pacienteSalvo = pacienteRepository.save(paciente);
            notificacaoService.notificarContaCriada(pacienteSalvo);
            return PacienteMapper.converterParaDto(pacienteSalvo);
        } catch (Exception ex) {
            keycloak.realm(realm).users().get(pacienteId).remove();
            throw new BadRequestException("Erro ao atribuir papel ao usuário no Keycloak: " + ex.getMessage());
        }
    }

    public LoginPacienteResponseDto loginPaciente(LogarPacienteRequestDto dto) {
        var restTemplate = new RestTemplate();
        String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);
        formData.add("grant_type", "password");
        formData.add("username", dto.cpf());
        formData.add("password", dto.senha());

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> requisicao = new HttpEntity<>(formData, headers);

        try {
            ResponseEntity<Map> resposta = restTemplate.postForEntity(tokenUrl, requisicao, Map.class);
            Map<String, Object> body = resposta.getBody();

            String token = (String) body.get("access_token");
            Integer validade = (Integer) body.get("expires_in");

            return new LoginPacienteResponseDto(token, validade/60);
        } catch (Exception ex) {
            System.out.println("Erro: " + ex.getMessage());
            throw new BadRequestException("Credenciais inválidas: " + ex.getMessage());
        }

    }
}
