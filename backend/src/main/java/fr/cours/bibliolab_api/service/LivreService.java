package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.LivreRequest;
import fr.cours.bibliolab_api.dto.LivreResponse;
import fr.cours.bibliolab_api.entity.Livre;
import fr.cours.bibliolab_api.exception.RessourceIntrouvableException;
import fr.cours.bibliolab_api.mapper.LivreMapper;
import fr.cours.bibliolab_api.repository.AuteurRepository;
import fr.cours.bibliolab_api.repository.LivreRepository;
import fr.cours.bibliolab_api.repository.LivreSpecifications;
import fr.cours.bibliolab_api.repository.ThemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Règles métier des livres : vérifie que l'auteur et le thème existent, nettoie le titre, convertit en DTO.
 * Lève des exceptions métier ; ne connaît ni les codes HTTP ni les réponses JSON.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LivreService {

    private final LivreRepository bookRepository;
    private final AuteurRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final LivreMapper bookMapper;

    /**
     * Une page de livres. Les deux filtres sont facultatifs : thème, et texte cherché dans le titre ou l'auteur.
     * Le filtre s'applique avant la pagination : le total compte tous les livres correspondants.
     */
    public Page<LivreResponse> findAll(Long themeId, String search, Pageable pageable) {
        List<Specification<Livre>> filters = new ArrayList<>();
        if (themeId != null) {
            filters.add(LivreSpecifications.hasTheme(themeId));
        }
        if (search != null && !search.isBlank()) {
            filters.add(LivreSpecifications.titleOrAuthorContains(search.trim()));
        }
        return bookRepository.findAll(Specification.allOf(filters), pageable).map(bookMapper::toResponse);
    }

    public LivreResponse findById(Long id) {
        return bookMapper.toResponse(getBookOrThrow(id));
    }

    @Transactional
    public LivreResponse create(LivreRequest request) {
        Livre book = new Livre();
        apply(book, request);
        Livre saved = bookRepository.save(book);
        log.info("Livre créé : id={}, titre={}", saved.getId(), saved.getTitle());
        return bookMapper.toResponse(saved);
    }

    @Transactional
    public LivreResponse update(Long id, LivreRequest request) {
        Livre book = getBookOrThrow(id);
        apply(book, request);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Livre book = getBookOrThrow(id);
        bookRepository.delete(book);
        log.info("Livre supprimé : id={}", id);
    }

    private void apply(Livre book, LivreRequest request) {
        book.setTitle(request.title().trim());
        book.setPublicationYear(request.publicationYear());
        book.setAuthor(authorRepository.findById(request.authorId())
                .orElseThrow(() -> new RessourceIntrouvableException("Auteur introuvable : " + request.authorId())));
        book.setTheme(themeRepository.findById(request.themeId())
                .orElseThrow(() -> new RessourceIntrouvableException("Thème introuvable : " + request.themeId())));
    }

    private Livre getBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livre introuvable : " + id));
    }
}
