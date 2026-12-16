package fr.cours.bibliolab_api.exception;

/** Livre, auteur ou thème introuvable (levée par le Service). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
