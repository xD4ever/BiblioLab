package fr.cours.bibliolab_api.exception;

/** Ressource déjà existante, par exemple un thème du même nom (levée par le Service). */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
