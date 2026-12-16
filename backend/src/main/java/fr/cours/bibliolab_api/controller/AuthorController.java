package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.AuthorRequest;
import fr.cours.bibliolab_api.dto.AuthorResponse;
import fr.cours.bibliolab_api.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Sur le modèle de ThemeController. */
@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService service;

    /** GET /api/authors → 200 */
    @GetMapping
    public List<AuthorResponse> getAuthors() {
        return service.findAll();
    }

    /** POST /api/authors → 201 + Location, 400 */
    @PostMapping
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        AuthorResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/authors/" + created.id())).body(created);
    }
}
