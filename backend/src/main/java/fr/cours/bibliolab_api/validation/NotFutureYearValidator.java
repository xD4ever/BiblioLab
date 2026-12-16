package fr.cours.bibliolab_api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

/** Vérifie @NotFutureYear : l'année est lue à chaque appel, la borne avance donc toute seule le 1er janvier. */
public class NotFutureYearValidator implements ConstraintValidator<NotFutureYear, Integer> {

    @Override
    public boolean isValid(Integer year, ConstraintValidatorContext context) {
        return year == null || year <= Year.now().getValue();
    }
}
