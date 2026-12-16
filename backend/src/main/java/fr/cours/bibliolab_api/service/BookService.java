package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.BookRequest;
import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.entity.Book;
import fr.cours.bibliolab_api.exception.ResourceNotFoundException;
import fr.cours.bibliolab_api.mapper.BookMapper;
import fr.cours.bibliolab_api.repository.AuthorRepository;
import fr.cours.bibliolab_api.repository.BookRepository;
import fr.cours.bibliolab_api.repository.BookSpecifications;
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
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final BookMapper bookMapper;

    /**
     * Une page de livres. Les deux filtres sont facultatifs : thème, et texte cherché dans le titre ou l'auteur.
     * Le filtre s'applique avant la pagination : le total compte tous les livres correspondants.
     */
    public Page<BookResponse> findAll(Long themeId, String search, Pageable pageable) {
        List<Specification<Book>> filters = new ArrayList<>();
        if (themeId != null) {
            filters.add(BookSpecifications.hasTheme(themeId));
        }
        if (search != null && !search.isBlank()) {
            filters.add(BookSpecifications.titleOrAuthorContains(search.trim()));
        }
        return bookRepository.findAll(Specification.allOf(filters), pageable).map(bookMapper::toResponse);
    }

    public BookResponse findById(Long id) {
        return bookMapper.toResponse(getBookOrThrow(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = new Book();
        apply(book, request);
        Book saved = bookRepository.save(book);
        log.info("Livre créé : id={}, titre={}", saved.getId(), saved.getTitle());
        return bookMapper.toResponse(saved);
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getBookOrThrow(id);
        apply(book, request);
        return bookMapper.toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = getBookOrThrow(id);
        bookRepository.delete(book);
        log.info("Livre supprimé : id={}", id);
    }

    private void apply(Book book, BookRequest request) {
        book.setTitle(request.title().trim());
        book.setPublicationYear(request.publicationYear());
        book.setAuthor(authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Auteur introuvable : " + request.authorId())));
        book.setTheme(themeRepository.findById(request.themeId())
                .orElseThrow(() -> new ResourceNotFoundException("Thème introuvable : " + request.themeId())));
    }

    private Book getBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre introuvable : " + id));
    }
}
