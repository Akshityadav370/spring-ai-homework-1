package com.spring_ai_homework_1.spring_ai_homework_1.service;

import com.spring_ai_homework_1.spring_ai_homework_1.types.SarcasticPoet;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    private final Map<String, ChatClient> clients;

    public SarcasticPoet getJoke(String language, String title, String model) {
        ChatClient client = clients.get(model);
        String prompt = """
                Write a sarcastic poem about {title} in {language} language. 
                Make it witty and humorous with a cynical tone. 
                """;
        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        String renderPrompt = promptTemplate.render(Map.of("title", title, "language", language));

        OllamaChatOptions options = OllamaChatOptions.builder()
                .format("json")
                .build();


        return client.prompt()
                .options(options)
                .user("""
Return ONLY JSON with fields:
title
rhyme_scheme
poem_text
""" + renderPrompt).advisors(
                        new SimpleLoggerAdvisor()
                )
                .call()
                .entity(SarcasticPoet.class);
    }
}
