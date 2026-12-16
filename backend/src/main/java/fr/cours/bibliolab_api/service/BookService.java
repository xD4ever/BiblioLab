package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.entity.Book;
import fr.cours.bibliolab_api.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Le Service appelle le Repository et transforme chaque Book en BookResponse.
 * La transformation se fait dans la transaction : les relations LAZY sont encore accessibles.
 */
@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getPublicationYear(),
                book.getAuthor().getId(),
                book.getAuthor().getName(),
                book.getTheme().getId(),
                book.getTheme().getName());
    }
}
