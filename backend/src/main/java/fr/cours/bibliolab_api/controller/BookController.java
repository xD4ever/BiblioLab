package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.BookRequest;
import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Reçoit la requête, déclenche la validation (@Valid), délègue au Service et choisit le code de réponse.
 * Aucune logique métier ici.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService service;

    /** GET /api/books (filtre facultatif ?themeId=1) → 200 */
    @GetMapping
    public List<BookResponse> getBooks(@RequestParam(required = false) Long themeId) {
        return service.findAll(themeId);
    }

    /** GET /api/books/{id} → 200, 404 */
    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return service.findById(id);
    }

    /** POST /api/books → 201 + Location, 400, 404 (auteur ou thème inconnu) */
    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        BookResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    /** PUT /api/books/{id} → 200, 400, 404 */
    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return service.update(id, request);
    }

    /** DELETE /api/books/{id} → 204, 404 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
