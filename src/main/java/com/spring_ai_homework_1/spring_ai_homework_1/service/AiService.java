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

    public void ingestSongsToVectorStore() {

        List<Document> songs = List.of(

                new Document(
                        "A song about hope and someone supporting you through dark times and emotional pain.",
                        Map.of("title", "Fix You", "genre", "Rock", "artist", "Coldplay", "year", 2005)
                ),

                new Document(
                        "An energetic anthem about not giving up and fighting through challenges.",
                        Map.of("title", "Eye of the Tiger", "genre", "Rock", "artist", "Survivor", "year", 1982)
                ),

                new Document(
                        "A joyful upbeat song celebrating happiness and positive vibes.",
                        Map.of("title", "Happy", "genre", "Pop", "artist", "Pharrell Williams", "year", 2013)
                ),

                new Document(
                        "A calm reflective song about self-discovery and emotional healing.",
                        Map.of("title", "Let It Be", "genre", "Rock", "artist", "The Beatles", "year", 1970)
                ),

                new Document(
                        "A romantic song about deep love and longing for someone special.",
                        Map.of("title", "All of Me", "genre", "Pop", "artist", "John Legend", "year", 2013)
                ),

                new Document(
                        "A sad emotional ballad about heartbreak and missing someone deeply.",
                        Map.of("title", "Someone Like You", "genre", "Pop", "artist", "Adele", "year", 2011)
                ),

                new Document(
                        "A motivational rock song about believing in yourself and achieving greatness.",
                        Map.of("title", "Hall of Fame", "genre", "Rock", "artist", "The Script", "year", 2012)
                ),

                new Document(
                        "A nostalgic song about youth, memories, and living life freely.",
                        Map.of("title", "Summer of '69", "genre", "Rock", "artist", "Bryan Adams", "year", 1984)
                ),

                new Document(
                        "A peaceful song about enjoying simple moments and escaping stress.",
                        Map.of("title", "Island in the Sun", "genre", "Pop", "artist", "Weezer", "year", 2001)
                ),

                new Document(
                        "A powerful song about rising above struggles and becoming stronger.",
                        Map.of("title", "Stronger", "genre", "Pop", "artist", "Kelly Clarkson", "year", 2011)
                )
        );

        vectorStore.add(songs);
    }

    public List<Document> similaritySearch(String text) {
        return vectorStore.similaritySearch(SearchRequest.builder().
                query(text).
                build());
    }

    public List<Document> getSimilarSongsByFeelingAndGenre(String feeling, String genre) {
        String filter = null;

        if (genre != null && !genre.isBlank()) {
            filter = "genre == '" + genre + "'";
        }

        SearchRequest request = SearchRequest.builder()
                .query(feeling)
                .topK(3)
                .filterExpression(filter)
                .build();

        return vectorStore.similaritySearch(request);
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
