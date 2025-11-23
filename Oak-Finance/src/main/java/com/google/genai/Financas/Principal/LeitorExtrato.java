package com.google.genai.Financas.Principal;

import com.google.genai.Client;
import com.google.genai.Financas.Config.Configuracao;
import com.google.genai.Financas.Service.LeitorPDF;


import java.io.IOException;
import java.io.InputStream;

public class LeitorExtrato {



    // Método para processar PDF diretamente de um InputStream
    public String processarExtrato(InputStream pdfInputStream) throws IOException {
        try {
            String textoExtrato = LeitorPDF.lerTextoDoPDF(pdfInputStream);

            Client client = Client.builder().apiKey(Configuracao.API_KEY).build();

            com.google.genai.types.GenerateContentResponse response = client.models.generateContent(
                    "gemini-2.5-flash",
                    textoExtrato + " " + Configuracao.PROMPT_PADRAO,
                    null
            );

            return response.text();
        } catch (IOException e) {
            System.out.println("Erro de leitura de arquivo ou comunicação: " + e.getMessage());
            return "Erro de leitura de arquivo ou comunicação: " + e.getMessage();
        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
            return "Erro inesperado: " + e.getMessage();
        }
    }
}