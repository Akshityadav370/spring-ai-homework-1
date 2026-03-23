package com.spring_ai_homework_1.spring_ai_homework_1.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RagServiceTest {
    @Autowired
    private RagService ragService;

    @Test
    public void testIngest() {
        ragService.processPdf();
    }

    @Test
    public void testAskAI() {
        System.out.println(ragService.askAI("Can I work from home on Monday?"));
        System.out.println(ragService.askAI("What is the expense limit without approval?"));
        System.out.println(ragService.askAI("Do I need to get approval for a $60 lunch expense?\n"));
        System.out.println(ragService.askAI("Can I wear jeans on a Tuesday?"));
        System.out.println(ragService.askAI("What are the core working hours?"));
        System.out.println(ragService.askAI("How many vacation days do I get per year?"));
        System.out.println(ragService.askAI("Can I work remotely on a Friday?"));

    }

}