package com.spring_ai_homework_1.spring_ai_homework_1.controller;

import com.spring_ai_homework_1.spring_ai_homework_1.service.AiService;
import com.spring_ai_homework_1.spring_ai_homework_1.types.SarcasticPoet;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PoemController {
    private final AiService aiService;

    @GetMapping("/poem")
    public ResponseEntity<SarcasticPoet> getJokePoem(
            @RequestParam String topic,
            @RequestParam(defaultValue = "English") String lang, @RequestParam(defaultValue ="ollamaClient") String model) {

        return ResponseEntity.ok(aiService.getJoke(lang, topic, model));
    }
}
