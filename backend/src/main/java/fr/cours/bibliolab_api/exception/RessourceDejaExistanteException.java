package fr.cours.bibliolab_api.exception;

/** Ressource déjà existante, par exemple un thème du même nom (levée par le Service). */
public class RessourceDejaExistanteException extends RuntimeException {

    public RessourceDejaExistanteException(String message) {
        super(message);
    }
}
