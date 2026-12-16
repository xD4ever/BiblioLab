package fr.cours.bibliolab_api.exception;

/** Livre, auteur ou thème introuvable (levée par le Service). */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
