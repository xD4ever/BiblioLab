package fr.cours.bibliolab_api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;

/**
 * L'année (un Integer) ne doit pas dépasser l'année en cours. Une valeur nulle est acceptée :
 * l'année de publication est facultative.
 * Contrairement à @Max(2100), la borne suit le calendrier : elle n'est jamais à mettre à jour.
 */
@Documented
@Constraint(validatedBy = AnneeNonFutureValidator.class)
@Target({FIELD, ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnneeNonFuture {

    String message() default "L'année ne peut pas dépasser l'année en cours";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
