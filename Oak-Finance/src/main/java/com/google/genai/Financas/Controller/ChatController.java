package com.google.genai.Financas.Controller;

import com.google.genai.Client;
import com.google.genai.Financas.Config.Configuracao;
import com.google.genai.types.GenerateContentResponse;
import org.apache.http.HttpException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@CrossOrigin("*")
@RequestMapping("/chat")
public class ChatController {

    @PostMapping
    public ResponseEntity<String> sendMessage(@RequestBody String userMessage) {
        try {
            Client client = Client.builder().apiKey(Configuracao.API_KEY).build();

            GenerateContentResponse response = client.models.generateContent(
                    "gemini-2.5-flash",
                    "Você é um assistente financeiro chamado Nuto. Responda a mensagem do usuário: " + userMessage,
                    null
            );

            return ResponseEntity.ok(response.text());
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Erro de comunicação com a IA: " + e.getMessage());
        } catch (HttpException e) {
            return ResponseEntity.status(500).body("Erro de requisição com a IA: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro inesperado: " + e.getMessage());
        }
    }
}