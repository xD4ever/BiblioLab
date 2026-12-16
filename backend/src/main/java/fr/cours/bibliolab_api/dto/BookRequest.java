package fr.cours.bibliolab_api.dto;

import fr.cours.bibliolab_api.validation.NotFutureYear;
import fr.cours.bibliolab_api.validation.StrictYearDeserializer;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.annotation.JsonDeserialize;

/**
 * Ce que le client a le droit d'envoyer pour créer ou modifier un livre :
 * pas d'id, des identifiants d'auteur et de thème (et non leurs noms).
 * L'année, facultative, est un entier (ni point ni virgule) compris entre 1 et l'année en cours.
 */
public record BookRequest(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 100, message = "Le titre ne doit pas dépasser 100 caractères")
        String title,

        @JsonDeserialize(using = StrictYearDeserializer.class)
        @Min(value = 1, message = "L'année doit être positive")
        @NotFutureYear
        Integer publicationYear,

        @NotNull(message = "L'auteur est obligatoire")
        Long authorId,

        @NotNull(message = "Le thème est obligatoire")
        Long themeId
) {
}
