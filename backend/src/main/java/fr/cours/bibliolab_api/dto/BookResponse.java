package fr.cours.bibliolab_api.dto;

/** Contrat JSON d'un livre renvoyé par l'API — ne pas renommer les champs. */
public record BookResponse(
        Long id,
        String title,
        Integer publicationYear,
        Long authorId,
        String authorName,
        Long themeId,
        String themeName
) {
}
