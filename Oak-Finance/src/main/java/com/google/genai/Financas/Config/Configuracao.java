package com.google.genai.Financas.Config;

public class Configuracao {
    // A API key deve ser configurada via variável de ambiente ou arquivo de configuração
    public static final String API_KEY = System.getenv("GEMINI_API_KEY") != null ?
        System.getenv("GEMINI_API_KEY") :
        "AIzaSyAsgRJ5ZcFJYjjBmd5ZwPo05Qpc-VipkK8"; // Valor padrão para desenvolvimento

    public static final String PROMPT_PADRAO = "Produza uma análise financeira seguindo exatamente este formato:\n" +
            "\n" +
            "A. Meus gastos (entradas e saídas)\n" +
            "– Resuma o período analisado.\n" +
            "– Separe entradas e saídas com valores totais.\n" +
            "– Liste os principais tipos de gastos em tópicos curtos.\n" +
            "– Inclua um parágrafo final com padrões e pontos de atenção.\n" +
            "– Texto direto, sem aspas e sem caracteres especiais.\n" +
            "– Máximo de 20 linhas.\n" +
            "\n" +
            "B. Dicas para melhorar e economizar\n" +
            "– Liste sugestões práticas e simples para reduzir gastos.\n" +
            "– Use frases curtas e objetivas.\n" +
            "– Máximo de 20 linhas.\n" +
            "\n" +
            "A resposta final deve vir exatamente nesse formato, com títulos 1 e 2. não use caracteres especiais e não use negrito, virgura e acentuação pode usar";
}