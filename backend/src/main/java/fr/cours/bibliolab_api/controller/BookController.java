package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    /** GET /api/books → 200 et la liste des livres (contrat JSON). */
    @GetMapping
    public List<BookResponse> getBooks() {
        return service.findAll();
    }
}
