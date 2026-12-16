package fr.cours.bibliolab_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Ce que le client a le droit d'envoyer pour créer ou modifier un livre :
 * pas d'id, des identifiants d'auteur et de thème (et non leurs noms).
 */
public record BookRequest(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 100, message = "Le titre ne doit pas dépasser 100 caractères")
        String title,

        @Min(value = 1, message = "L'année doit être positive")
        @Max(value = 2100, message = "L'année est invalide")
        Integer publicationYear,

        @NotNull(message = "L'auteur est obligatoire")
        Long authorId,

        @NotNull(message = "Le thème est obligatoire")
        Long themeId
) {
}
