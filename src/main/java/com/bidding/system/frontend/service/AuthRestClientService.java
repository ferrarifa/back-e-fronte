package com.bidding.system.frontend.service;

import com.bidding.system.frontend.model.EditalDTO;
import com.bidding.system.frontend.model.UserDTO;
import com.bidding.system.frontend.model.UserRequestDTO;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthRestClientService {

    private final RestClient restClient;

    public AuthRestClientService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:9000/api")
                .build();
    }

    public String logar(UserRequestDTO user) {
        return restClient.post()
                .uri("/autenticar/logar")
                .body(user)
                .retrieve()
                .body(String.class);
    }
    
    public void registrar(UserDTO user) {
        if(!user.getSenha().equals(user.getConfirmarSenha())) {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(400), 
                    "Senha e Confirmar Senha Diferentes");
        }
        user.setRole("FORNECEDOR");
        restClient.post()
                .uri("/autenticar/registrar")
                .body(user)
                .retrieve()
                .body(String.class);
    }

    public List<EditalDTO> listarEditais(String token) {
        EditalDTO[] editais = restClient.get()
                .uri("/editais")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(EditalDTO[].class);

        return Arrays.asList(editais);
    }
    
    public void criarEdital(EditalDTO edital, String token) {
        edital.setStatus("ABERTO"); // Todo edital nasce aberto
        restClient.post()
                .uri("/editais")
                .header("Authorization", "Bearer " + token)
                .body(edital)
                .retrieve()
                .toBodilessEntity(); // Retorna vazio se der sucesso
    }
    
    public void cadastrarLance(Long idEdital, com.bidding.system.frontend.model.LanceDTO lance, String token) {
        restClient.post()
                .uri("/editais/" + idEdital + "/lances")
                .header("Authorization", "Bearer " + token)
                .body(lance)
                .retrieve()
                .toBodilessEntity();
    }
}