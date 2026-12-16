package fr.cours.bibliolab_api.dto;

/**
 * bookCount : nombre de livres de l'auteur, calculé par la base.
 * Le frontend ne peut plus le compter lui-même : GET /api/books ne renvoie qu'une page de livres.
 */
public record AuthorResponse(Long id, String name, long bookCount) {
}
