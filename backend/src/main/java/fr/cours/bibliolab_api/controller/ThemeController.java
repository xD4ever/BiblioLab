package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.ThemeRequest;
import fr.cours.bibliolab_api.dto.ThemeResponse;
import fr.cours.bibliolab_api.service.ThemeService;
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

@RestController
@RequestMapping("/api/themes")
@RequiredArgsConstructor
public class ThemeController {

    private final ThemeService service;

    /** GET /api/themes → 200 */
    @GetMapping
    public List<ThemeResponse> getThemes() {
        return service.findAll();
    }

    /** POST /api/themes → 201 + Location, 400, 409 (nom déjà existant) */
    @PostMapping
    public ResponseEntity<ThemeResponse> create(@Valid @RequestBody ThemeRequest request) {
        ThemeResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/themes/" + created.id())).body(created);
    }
}
