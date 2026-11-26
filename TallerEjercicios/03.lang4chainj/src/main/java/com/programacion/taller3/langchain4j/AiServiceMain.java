package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.AsistenteProgramacion;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class AiServiceMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
                .logRequests(true)
//                .logResponses(false)
                .build();
        var asistente = AiServices.create(AsistenteProgramacion.class, chatModel);
        //var respuesta = asistente.responderPregunta("Que es langchain4j?");
        //System.out.println("respuesta = " + respuesta);
        System.out.println("-----------------------------------------------");
        String contexto = """
                Para obtener el titulo de ingeniero en Sistemas computacionales.
                Se deben cumplir con los siguientes requisitos:
                1. Aprobar la totalidad de los creditos del plan de estudios vigente (incluyendo asignaturas basicas, profesionales y optativas).
                2. Completar al menos 240 horas de practicas preprofesionales o pasantias en el area de sistemas o tecnologia.
                3. Elaborar, presentar y sustentar un trabajo de titulacion (tesis, proyecto tecnico o examen complexivo).
                4. Acreditar suficiencia en el idioma ingles (nivel B1 o superior) y aprobar las horas de vinculacion con la sociedad.
                """;
        var respuesta2 = asistente.consultar("Cuales son los requisitos para obtener el titulo de ingeniero en Sistemas computacionales?", contexto);
        System.out.println("respuesta2 = " + respuesta2);
    }
}
