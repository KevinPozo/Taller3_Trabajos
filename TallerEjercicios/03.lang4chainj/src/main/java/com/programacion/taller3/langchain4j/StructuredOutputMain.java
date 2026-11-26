package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

record Persona(String nombre, int edad, String ciudad, String correo){

}
interface Extractor{
    @UserMessage("Extrae la informacion de contacto del siguiente texto: {{texto}}")
    Persona extraerInformacionContacto(@V("texto") String texto);
}
public class StructuredOutputMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
//                .logResponses(false)
                .build();
        var extractor = AiServices.builder(Extractor.class)
                .chatModel(chatModel)
                .build();
        String texto = """
        Hola mi nombre es Kevin Loya, tengo 26 años y vivo en la ciudad de Lima
        Puedes contactarme al correo de: sikario1985@gmail.com
        """;
        var persona = extractor.extraerInformacionContacto(texto);
        System.out.println("persona = " + persona);
    }
}
