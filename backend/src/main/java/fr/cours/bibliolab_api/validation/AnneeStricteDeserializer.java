package fr.cours.bibliolab_api.validation;

import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

/**
 * Lit une année en n'acceptant qu'un entier JSON : 1965.
 * Par défaut, Jackson accepte aussi 1965.5 (tronqué en 1965 sans prévenir) et "1965" (texte converti) ;
 * ici, ces valeurs sont refusées et l'API répond 400 avec un message clair.
 * null n'arrive pas jusqu'ici : Jackson le gère seul, et l'année reste facultative.
 */
public class AnneeStricteDeserializer extends ValueDeserializer<Integer> {

    static final String MESSAGE = "L'année doit être un nombre entier, sans point ni virgule";

    @Override
    public Integer deserialize(JsonParser parser, DeserializationContext context) {
        if (parser.currentToken() == JsonToken.VALUE_NUMBER_INT
                && parser.getNumberType() == JsonParser.NumberType.INT) {
            return parser.getIntValue();
        }
        throw new ValeurJsonInvalideException(parser, MESSAGE);
    }
}
