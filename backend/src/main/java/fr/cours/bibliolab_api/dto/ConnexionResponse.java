package fr.cours.bibliolab_api.dto;

/** Réponse de POST /api/auth/login : le JWT à renvoyer dans « Authorization: Bearer <token> ». */
public record ConnexionResponse(String token, String username, String role) {
}
