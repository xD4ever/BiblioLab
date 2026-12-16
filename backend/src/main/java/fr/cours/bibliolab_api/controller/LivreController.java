package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.LivreRequest;
import fr.cours.bibliolab_api.dto.LivreResponse;
import fr.cours.bibliolab_api.service.LivreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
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

/**
 * Reçoit la requête, déclenche la validation (@Valid), délègue au Service et choisit le code de réponse.
 * Aucune logique métier ici.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class LivreController {

    /** Taille d'une page quand le client ne précise pas ?size (le maximum est fixé dans application.properties). */
    public static final int DEFAULT_PAGE_SIZE = 10;

    private final LivreService service;

    /**
     * GET /api/books → 200, une page de livres : { "content": [...], "page": { size, number, totalElements, totalPages } }.
     * Paramètres facultatifs : ?page=0 (numérotée à partir de 0), ?size=10, ?sort=title,asc,
     * ?themeId=1, ?search=dune (titre ou auteur). Spring construit le Pageable à partir de page, size et sort.
     * PagedModel fixe un format JSON stable, au lieu de sérialiser l'objet Page interne de Spring Data.
     */
    @GetMapping
    public PagedModel<LivreResponse> getBooks(
            @RequestParam(required = false) Long themeId,
            @RequestParam(required = false) String search,
            @ParameterObject @PageableDefault(size = DEFAULT_PAGE_SIZE, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.findAll(themeId, search, pageable));
    }

    /** GET /api/books/{id} → 200, 404 */
    @GetMapping("/{id}")
    public LivreResponse getBook(@PathVariable Long id) {
        return service.findById(id);
    }

    /** POST /api/books → 201 + Location, 400, 404 (auteur ou thème inconnu) */
    @PostMapping
    public ResponseEntity<LivreResponse> create(@Valid @RequestBody LivreRequest request) {
        LivreResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    /** PUT /api/books/{id} → 200, 400, 404 */
    @PutMapping("/{id}")
    public LivreResponse update(@PathVariable Long id, @Valid @RequestBody LivreRequest request) {
        return service.update(id, request);
    }

    /** DELETE /api/books/{id} → 204, 404 */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
