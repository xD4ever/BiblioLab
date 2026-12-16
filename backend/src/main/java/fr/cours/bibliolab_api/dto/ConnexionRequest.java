package fr.cours.bibliolab_api.dto;

import jakarta.validation.constraints.NotBlank;

public record ConnexionRequest(
        @NotBlank(message = "L'identifiant est obligatoire") String username,
        @NotBlank(message = "Le mot de passe est obligatoire") String password
) {
}
