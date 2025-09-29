package com.example.bankcards.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Random;

@RestController
public class FunController {

    private final List<String> tips = List.of(
            "Не забывай пить воду 💧",
            "Сделай паузу и потянись 🧘‍♂️",
            "Отправь другу смешной мем 😂",
            "Сегодня — отличный день для экспериментов 🔬",
            "Если что-то сломалось, смотри на это как на квест 🕹️"
    );

    private final Random random = new Random();

    @GetMapping("/tip")
    public String getTips() {
        int idx = random.nextInt(tips.size());
        return tips.get(idx);
    }
}
