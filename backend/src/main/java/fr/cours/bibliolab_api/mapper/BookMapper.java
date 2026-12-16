package fr.cours.bibliolab_api.mapper;

import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.entity.Book;
import org.springframework.stereotype.Component;

/** Convertit l'entité Book en BookResponse : l'entité JPA ne sort jamais de l'API. */
@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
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
