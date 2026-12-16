package fr.cours.bibliolab_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Premier endpoint : vérifie que Spring Boot démarre et répond (GET /api/hello). */
@RestController
public class BonjourController {

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello BiblioLab";
    }
}
