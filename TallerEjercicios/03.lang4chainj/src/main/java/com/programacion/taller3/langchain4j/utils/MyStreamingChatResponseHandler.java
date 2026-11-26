package com.programacion.taller3.langchain4j.utils;

import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;

import java.util.concurrent.atomic.AtomicInteger;

public class MyStreamingChatResponseHandler implements StreamingChatResponseHandler {

    private final AtomicInteger count;

    public MyStreamingChatResponseHandler() {
        this.count = new AtomicInteger(0);
    }

    @Override
    public void onPartialResponse(String partialResponse) {
        count.incrementAndGet();
        System.out.print(partialResponse);
    }

    @Override
    public void onCompleteResponse(ChatResponse completeResponse) {
        System.out.println();
        System.out.println("Complete response received: " + completeResponse);
        System.out.println("Total respuestas parciales: " + count.get());
    }

    @Override
    public void onError(Throwable error) {
        System.out.println("Error occurred during streaming: " + error.getMessage());
        error.printStackTrace();
    }
}

