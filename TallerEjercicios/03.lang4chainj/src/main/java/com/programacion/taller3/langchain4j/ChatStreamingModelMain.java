package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.MyStreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

public class ChatStreamingModelMain {

    static void main() throws InterruptedException {
        var chatModel = OpenAiStreamingChatModel.builder()
                .apiKey(ChatModelMain.KEY)
                .modelName(ChatModelMain.MODEL)
                .baseUrl(ChatModelMain.BASE_URL)
//                .logRequests(true)
//                .logResponses(false)
                .build();
        chatModel.chat("Que es Javascript?", new MyStreamingChatResponseHandler());
        Thread.currentThread().join();
    }
}
