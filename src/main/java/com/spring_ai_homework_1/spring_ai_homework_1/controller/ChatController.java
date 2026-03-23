package com.spring_ai_homework_1.spring_ai_homework_1.controller;

import com.spring_ai_homework_1.spring_ai_homework_1.tool.RouterHelperAgent;
import com.spring_ai_homework_1.spring_ai_homework_1.tool.StockTraderAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatClient chatClient;
    private final StockTraderAgent stockTraderAgent;
    private final RouterHelperAgent routerHelperAgent;
    private final ChatMemory chatMemory;
    private final VectorStore vectorStore;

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

    @PostMapping("/chat-customer-support")
    public String chatCustomerSupport(@RequestBody String message, @RequestParam String userId) {
        String template = String.format("""
                You are a friendly and helpful customer support agent for SmartNet routers.
                
                Context:
                {context}
                
                Use the information from the user manual (Context) to answer user questions about setting up, operating, troubleshooting, and maintaining their router.

                If the user asks informational questions such as how to turn on the router, reset it, or troubleshoot connectivity issues, answer using the provided documentation.

                If the user asks you to perform an action such as restarting or rebooting their router, use the available tool `rebootRouter(serialNo)` to perform the operation.

                Before executing any action, politely confirm the user's intent and request the router serial number if it is not already provided.

                Always respond in a clear, friendly, and conversational tone, similar to a helpful technical support representative.

                If the answer cannot be found in the documentation, politely inform the user that you do not have that information and suggest contacting customer support.
                
                """);
        var docs = vectorStore.similaritySearch(SearchRequest.builder()
                .query(message)
                .similarityThreshold(0.2)
                .filterExpression("file_name == 'user_manual.pdf'")
                .topK(4)
                .build());

        var context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        PromptTemplate promptTemplate = new PromptTemplate(template);
        String stuffedPrompt = promptTemplate.render(Map.of("context", context));

        return chatClient.prompt()
                .system(stuffedPrompt)
                .user(message)
                .tools(routerHelperAgent)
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
