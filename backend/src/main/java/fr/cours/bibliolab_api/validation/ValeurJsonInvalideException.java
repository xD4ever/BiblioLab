package fr.cours.bibliolab_api.validation;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.exc.MismatchedInputException;

/**
 * Levée pendant la lecture du JSON quand une valeur n'a pas le format attendu (par exemple une année 1965.5).
 * Son message est destiné à l'utilisateur : le GestionnaireGlobalExceptions le renvoie tel quel, précédé du champ.
 */
public class ValeurJsonInvalideException extends MismatchedInputException {

    public ValeurJsonInvalideException(JsonParser parser, String message) {
        super(parser, message);
    }
}
