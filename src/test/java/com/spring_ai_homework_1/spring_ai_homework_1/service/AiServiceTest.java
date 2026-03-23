package com.spring_ai_homework_1.spring_ai_homework_1.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiServiceTest {

    @Autowired
    private AiService aiService;

    @Test
    public void testJoke() {
        var joke = aiService.getJoke("English", "Java", "openAiClient");
        System.out.println(joke);
    }

    @Test
    public void testEmbedText() {
        var embed = aiService.getEmbedding("First embedding text");
        System.out.println(embed.length);
        System.out.println(embed);
        for (float e: embed) {
            System.out.println(e+" ");
        }
    }

    @Test
    public void testStoreData() {
        aiService.ingestSongsToVectorStore();
    }

    @Test
    public void testSimilaritySearch() {
        var res = aiService.similaritySearch("movies of different genre");
        for (var doc: res) {
            System.out.println(doc);
        }
    }

    @Test
    public void testSongGenerationg() {
        System.out.println(aiService.getSimilarSongsByFeelingAndGenre("I'm feeling happy", "Rock"));
        System.out.println(aiService.getSimilarSongsByFeelingAndGenre("I'm feeling happy", ""));

        System.out.println(aiService.getSimilarSongsByFeelingAndGenre("I am feeling sad and want to give up.", "sad"));
        System.out.println(aiService.getSimilarSongsByFeelingAndGenre("I am feeling sad and want to give up.", ""));
    }
}