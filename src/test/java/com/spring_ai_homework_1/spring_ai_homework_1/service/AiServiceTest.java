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
}