package com.programacion.taller3.langchain4j;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


interface MiAsistente {
    @SystemMessage("""
            Eres un asistente útil.
            Utiliza las herramientas disponibles para responder a las preguntas del usuario.
            """)
    String chat(String mensaje);
}

class MisHerramientas {
    @Tool("Obtiene la fecha y hora actual del sistema")
    String obtenerHoraActual() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}

public class FunctionCallingMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
//                .logRequests(true)
//                .logResponses(false)
                .build();

        var asistente = AiServices.builder(MiAsistente.class)
                .chatModel(chatModel)
                .tools(new MisHerramientas())
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();

        var respuesta = asistente.chat("¿Qué hora es?");
        System.out.println("respuesta = " + respuesta);
    }
}
