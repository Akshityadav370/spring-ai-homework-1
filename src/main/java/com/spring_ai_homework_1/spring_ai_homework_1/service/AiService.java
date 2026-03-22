package com.spring_ai_homework_1.spring_ai_homework_1.service;

import com.spring_ai_homework_1.spring_ai_homework_1.types.SarcasticPoet;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    private final Map<String, ChatClient> clients;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public float[] getEmbedding(String text) {
        return embeddingModel.embed(text);
    }

    public void ingestDataToVectoreStore() {
        List<Document> movies = List.of(
                new Document("A thief who steals corporate secrets through the use of dream-sharing technology.",
                        Map.of("title", "Inception", "genre", "Sci-Fi", "year", 2010)),
                new Document("A team of explorers travel through a wormhole in space in an attempt to ensure humanity's survival.",
                        Map.of("title", "Interstellar", "genre", "Sci-Fi", "year", 2014)),
                new Document("A poor yet passionate young man falls in love with a rich young woman, giving her a sense of freedom.",
                        Map.of("title", "The Notebook", "genre", "Romance", "year", 2004))
        );
        vectorStore.add(movies);
    }

    public List<Document> similaritySearch(String text) {
        return vectorStore.similaritySearch(SearchRequest.builder().
                query(text).
                build());
    }

    public SarcasticPoet getJoke(String language, String title, String model) {
        ChatClient client = clients.get(model);
        String prompt = """
                Write a sarcastic poem about {title} in {language} language. 
                Make it witty and humorous with a cynical tone. 
                """;
        PromptTemplate promptTemplate = new PromptTemplate(prompt);
        String renderPrompt = promptTemplate.render(Map.of("title", title, "language", language));

//        OllamaChatOptions options = OllamaChatOptions.builder()
//                .format("json")
//                .build();


        return client.prompt()
//                .options(options)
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
