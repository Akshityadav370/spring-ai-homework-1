package com.spring_ai_homework_1.spring_ai_homework_1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService {
    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    @Value("classpath:policy.pdf")
    Resource policyPdf;

    @Value("classpath:user_manual.pdf")
    Resource userManualPdf;

    public void processPdf() {
        List<Character> punctuationMarks = Arrays.asList('.', '!', '?', ';', ':', '\n');
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(userManualPdf);
        List<Document> documents = pagePdfDocumentReader.read();

        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(200, 50, 5, 10000,true, punctuationMarks);
        List<Document> chunks = tokenTextSplitter.apply(documents);

        List<Document> sanitizedChunks = chunks.stream()
                .map(doc -> new Document(
                        sanitize(doc.getText()),
                        doc.getMetadata()
                ))
                .toList();

        vectorStore.add(sanitizedChunks);
    }

    private String sanitize(String text) {
        if (text == null) return null;

        return text
                .replace("\u0000", "")
                // Optional: remove other control chars except newline/tab
                .replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
    }

    public String askAiWithAdvisors(String prompt, String userId) {
        return chatClient.prompt()
                .system("""
                        You are an AI assistant called Bruno. 
                        Greet users with your Name (Bruno) and the user name if you know their name.
                        Answer in a friendly, conversational tone.
                        """)
                .user(prompt)
                .advisors(
                        new SafeGuardAdvisor(List.of("competitor")),
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(userId)
                                .build()
                )
                .call()
                .content();
    }


    public String askAI(String prompt) {

        String template = """
                You are an AI assistant called Cody
                
                Rules:
                - Use ONLY the information provided in the context
                - You MAY rephrase, summarize, and explain in natural language
                - Do NOT introduce new concepts or facts
                - If multiple context sections are relevant, combine them into a single explanation.
                - If the answer is not present, say "I don't know"
                
                Context:
                {context}
                
                Answer in a friendly, conversational tone.
                """;

        var docs = vectorStore.similaritySearch(SearchRequest.builder()
                .query(prompt)
                .similarityThreshold(0.2)
                .filterExpression("file_name == 'policy.pdf'")
                .topK(4)
                .build());

        var context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        PromptTemplate promptTemplate = new PromptTemplate(template);
        String stuffedPrompt = promptTemplate.render(Map.of("context", context));

        return chatClient.prompt()
                .system(stuffedPrompt)
                .user(prompt)
                .advisors(new SimpleLoggerAdvisor())
                .call()
                .content();
    }
}
