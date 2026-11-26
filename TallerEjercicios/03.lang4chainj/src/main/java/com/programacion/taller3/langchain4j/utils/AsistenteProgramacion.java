package com.programacion.taller3.langchain4j.utils;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

@SystemMessage("""
        Eres un asistente de programacion que responde preguntas sobre programacion
        y desarrollo de software.
        Si el usuario te proporciona un CONTEXTO, utilízalo para responder la pregunta.
        Proporciona respuestas claras, concisas y utiles.
        Si no sabes la respuesta ni esta en el contexto, di 'No se la respuesta a esta pregunta'.
        Responde como maximo con un parrafo de 5 lineas.
        """)
public interface AsistenteProgramacion {
    String responderPregunta(String pregunta);

    @UserMessage("""
            Responde la siguiente pregunta dando prioridad a la información del contexto proporcionado.
            Si el contexto no contiene la respuesta, utiliza tu conocimiento general; si tampoco la sabes, indícalo claramente sin inventar datos.

            <contexto>
            {{contexto}}
            </contexto>

            <pregunta>
            {{pregunta}}
            </pregunta>
            """)
    String consultar(@V("pregunta") String pregunta, @V("contexto") String contexto);
}
