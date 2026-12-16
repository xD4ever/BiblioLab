package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.entity.Book;
import fr.cours.bibliolab_api.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Le Service appelle le Repository et transforme chaque Book en BookResponse.
 * La transformation se fait dans la transaction : les relations LAZY sont encore accessibles.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private BookResponse toResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .publicationYear(book.getPublicationYear())
                .authorId(book.getAuthor().getId())
                .authorName(book.getAuthor().getName())
                .themeId(book.getTheme().getId())
                .themeName(book.getTheme().getName())
                .build();
    }
}
