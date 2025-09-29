package com.example.bankcards.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String home() {
        return "Приложение работает!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Привет, SpringBoot!";
    }
}
