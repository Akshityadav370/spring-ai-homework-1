package com.spring_ai_homework_1.spring_ai_homework_1.controller;

import com.spring_ai_homework_1.spring_ai_homework_1.tool.StockTraderAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatClient chatClient;
    private final StockTraderAgent stockTraderAgent;
    private final ChatMemory chatMemory;

    @PostMapping("/chat")
    public String chat(@RequestBody String message, @RequestParam String userId) {
        String systemPrompt = String.format("""
                You are a friendly stock trader agent. 
                Use the available tools(get_stock_price, buy_stocks) to get, buy and sell stocks of companies. 
                Always confirm actions with the user when possible. 
                """);

        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .tools(stockTraderAgent)
                .advisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(userId)
                                .build()
                )
                .call()
                .content();
    }
}
