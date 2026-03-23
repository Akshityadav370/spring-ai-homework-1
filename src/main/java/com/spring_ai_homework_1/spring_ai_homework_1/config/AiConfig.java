package com.spring_ai_homework_1.spring_ai_homework_1.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.io.IOException;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultAdvisors(
                new SimpleLoggerAdvisor()
        ).build();
    }

    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository chatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(3)
                .build();
    }

    @Bean
    public RestClientCustomizer stripExtraBodyCustomizer() {
        return restClientBuilder -> restClientBuilder
                .requestFactory(new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory()))
                .requestInterceptor(new ClientHttpRequestInterceptor() {
                    private final ObjectMapper mapper = new ObjectMapper();

                    @Override
                    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                                        ClientHttpRequestExecution execution) throws IOException {
                        try {
                            ObjectNode json = (ObjectNode) mapper.readTree(body);
                            boolean modified = false;

                            if (json.has("extra_body")) {
                                json.remove("extra_body");
                                modified = true;
                            }
                            if (json.has("metadata")) {
                                json.remove("metadata");
                                modified = true;
                            }

                            if (modified) {
                                body = mapper.writeValueAsBytes(json);
                                request.getHeaders().set(HttpHeaders.CONTENT_LENGTH,
                                        String.valueOf(body.length));
                            }
                        } catch (Exception ignored) {
                            // not JSON — pass through unchanged
                        }
                        return execution.execute(request, body);
                    }
                });
    }
}