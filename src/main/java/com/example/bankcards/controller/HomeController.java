package com.example.bankcards.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Random;

@Controller
public class HomeController {

    private final Random random = new Random();

    @GetMapping("/")
    public String home(Model model) {
        // Вероятность 20%, что выпадет рикролл
        if (random.nextInt(5) == 0) {
            return "redirect:https://www.youtube.com/watch?v=dQw4w9WgXcQ";
        }
        return "home";
    }
}