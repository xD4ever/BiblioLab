package fr.cours.bibliolab_api.mapper;

import fr.cours.bibliolab_api.dto.LivreResponse;
import fr.cours.bibliolab_api.entity.Livre;
import org.springframework.stereotype.Component;

/** Convertit l'entité Livre en LivreResponse : l'entité JPA ne sort jamais de l'API. */
@Component
public class LivreMapper {

    public LivreResponse toResponse(Livre book) {
        return LivreResponse.builder()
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
