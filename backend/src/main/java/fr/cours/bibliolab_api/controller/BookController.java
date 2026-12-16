package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    // Injection par constructeur : Lombok génère le constructeur des champs final.
    private final BookService service;

    /** GET /api/books → 200 et la liste des livres (contrat JSON). Le CRUD complet arrive avec LIB-11. */
    @GetMapping
    public List<BookResponse> getBooks() {
        return service.findAll(null);
    }
}
