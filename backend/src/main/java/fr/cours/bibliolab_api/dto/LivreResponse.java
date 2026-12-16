package fr.cours.bibliolab_api.dto;

import lombok.Builder;

/** Contrat JSON d'un livre renvoyé par l'API — ne pas renommer les champs. */
@Builder
public record LivreResponse(
        Long id,
        String title,
        Integer publicationYear,
        Long authorId,
        String authorName,
        Long themeId,
        String themeName
) {
}
