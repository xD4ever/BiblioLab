package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Livre;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Filtres de la liste des livres, combinables entre eux (Specification.allOf) et avec la pagination.
 * Un filtre absent n'ajoute aucune condition : pas de « :param is null » dans une requête écrite à la main.
 */
public final class LivreSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private LivreSpecifications() {
    }

    /** Livres du thème donné. */
    public static Specification<Livre> hasTheme(Long themeId) {
        return (root, query, cb) -> cb.equal(root.get("theme").get("id"), themeId);
    }

    /** Titre ou nom de l'auteur contenant le texte, sans tenir compte des majuscules. */
    public static Specification<Livre> titleOrAuthorContains(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern, LIKE_ESCAPE),
                cb.like(cb.lower(root.get("author").get("name")), pattern, LIKE_ESCAPE));
    }

    /** « 100% » doit chercher le caractère %, pas « n'importe quoi » : on échappe les jokers de LIKE. */
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
