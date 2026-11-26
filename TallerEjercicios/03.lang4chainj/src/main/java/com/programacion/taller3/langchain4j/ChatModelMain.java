package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class ChatModelMain {
    /*
     * Ejemplo para servidor local llama.cpp:
     *   ./llama-server -m ./modelos/tu-modelo.gguf --port 8080
     *
     * Puedes configurar en tu maquina mediante variables de entorno:
     *   OPENAI_BASE_URL (ej: http://localhost:8080/v1 o https://api.groq.com/openai/v1)
     *   OPENAI_API_KEY  (ej: tu API key de Groq/OpenAI, o "no-key" en local)
     *   OPENAI_MODEL    (ej: gemma o qwen/qwen3-32b)
     */
    final static String BASE_URL = System.getenv().getOrDefault("OPENAI_BASE_URL", "http://localhost:8080/v1");
    final static String KEY = System.getenv().getOrDefault("OPENAI_API_KEY", "no-key");
    final static String MODEL = System.getenv().getOrDefault("OPENAI_MODEL", "gemma");

    static void main() {
        OpenAiChatModel chatMOdel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .logRequests(true)
                .logResponses(true)
                .customHeaders(
                        java.util.Map.of("x-opencode-session", "123"))
                .build();
        var respuesta = chatMOdel.chat("Que es el Atomic Integer de Java?");
        System.out.println("respuesta = " + respuesta);
    }
}
