package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.BookRequest;
import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.entity.Author;
import fr.cours.bibliolab_api.entity.Book;
import fr.cours.bibliolab_api.entity.Theme;
import fr.cours.bibliolab_api.exception.ResourceNotFoundException;
import fr.cours.bibliolab_api.mapper.BookMapper;
import fr.cours.bibliolab_api.repository.AuthorRepository;
import fr.cours.bibliolab_api.repository.BookRepository;
import fr.cours.bibliolab_api.repository.ThemeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Règles du Service, sans Spring ni base : les repositories sont des doubles Mockito. */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private AuthorRepository authorRepository;
    @Mock
    private ThemeRepository themeRepository;

    private BookService bookService;
    private Author herbert;
    private Theme scienceFiction;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository, authorRepository, themeRepository, new BookMapper());

        herbert = new Author();
        herbert.setId(1L);
        herbert.setName("Frank Herbert");

        scienceFiction = new Theme();
        scienceFiction.setId(1L);
        scienceFiction.setName("Science-fiction");
    }

    private Book dune() {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Dune");
        book.setPublicationYear(1965);
        book.setAuthor(herbert);
        book.setTheme(scienceFiction);
        return book;
    }

    @Test
    void findAll_withoutTheme_returnsAllBooksAsResponses() {
        when(bookRepository.findAll()).thenReturn(List.of(dune()));

        List<BookResponse> result = bookService.findAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Dune");
        assertThat(result.get(0).authorName()).isEqualTo("Frank Herbert");
        assertThat(result.get(0).themeName()).isEqualTo("Science-fiction");
    }

    @Test
    void findAll_withTheme_usesThemeFilter() {
        when(bookRepository.findByThemeId(1L)).thenReturn(List.of(dune()));

        List<BookResponse> result = bookService.findAll(1L);

        assertThat(result).extracting(BookResponse::title).containsExactly("Dune");
        verify(bookRepository, never()).findAll();
    }

    @Test
    void findById_unknownId_throwsResourceNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Livre introuvable : 99");
    }

    @Test
    void create_validRequest_trimsTitleAndReturnsResponse() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(herbert));
        when(themeRepository.findById(1L)).thenReturn(Optional.of(scienceFiction));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book saved = invocation.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        BookResponse created = bookService.create(new BookRequest("  Le Messie de Dune  ", 1969, 1L, 1L));

        assertThat(created.id()).isEqualTo(3L);
        assertThat(created.title()).isEqualTo("Le Messie de Dune");
        assertThat(created.authorName()).isEqualTo("Frank Herbert");
    }

    @Test
    void create_unknownAuthor_throwsResourceNotFoundAndSavesNothing() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.create(new BookRequest("Livre fantôme", 2000, 99L, 1L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Auteur introuvable : 99");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void update_unknownId_throwsResourceNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.update(99L, new BookRequest("Dune", 1965, 1L, 1L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Livre introuvable : 99");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void delete_existingBook_deletesIt() {
        Book dune = dune();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(dune));

        bookService.delete(1L);

        verify(bookRepository).delete(dune);
    }
}
