package com.spring_ai_homework_1.spring_ai_homework_1.config;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

//    @Value("${OPENAI_API_KEY}")@Value("${OPENAI_API_KEY}")
    private String apiKey;

    @PostConstruct
    public void printKey() {
        System.out.println("OPENAI KEY: " + apiKey);
    }
//    private String apiKey;
//
//    @PostConstruct
//    public void printKey() {
//        System.out.println("OPENAI KEY: " + apiKey);
//    }

//    @Bean("ollamaClient")
//    public ChatClient ollamaClient(@Qualifier("ollamaChatModel") ChatModel model) {
//        return ChatClient.builder(model).build();
//    }

    @Bean("openAiClient")
    public ChatClient openAiClient(@Qualifier("openAiChatModel") ChatModel model) {
        return ChatClient.builder(model).build();
    }
}