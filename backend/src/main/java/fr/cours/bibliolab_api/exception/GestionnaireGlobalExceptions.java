package fr.cours.bibliolab_api.exception;

import fr.cours.bibliolab_api.dto.ErreurApi;
import fr.cours.bibliolab_api.validation.ValeurJsonInvalideException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Le Service lève une exception métier ; seul ce gestionnaire décide du code HTTP.
 * Toutes les erreurs ont le même format JSON (ErreurApi), sans trace Java.
 */
@Slf4j
@RestControllerAdvice
public class GestionnaireGlobalExceptions {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurApi> handleNotFound(RessourceIntrouvableException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RessourceDejaExistanteException.class)
    public ResponseEntity<ErreurApi> handleDuplicate(RessourceDejaExistanteException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Identifiants de connexion invalides (étape M). */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErreurApi> handleBadCredentials(BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /** Rôle insuffisant détecté dans un contrôleur (par exemple avec @PreAuthorize). */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, "Accès interdit");
    }

    /** Échec d'une annotation de validation (@NotBlank, @Size…) sur le DTO : « champ : message ; … ». */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> error.getField() + " : " + error.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        return build(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Corps de requête absent ou JSON mal formé.
     * Exception : une valeur refusée à la lecture (année 1965.5…) renvoie son propre message, « champ : message ».
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> handleUnreadableBody(HttpMessageNotReadableException ex) {
        if (ex.getMostSpecificCause() instanceof ValeurJsonInvalideException invalid) {
            return build(HttpStatus.BAD_REQUEST, fieldName(invalid) + invalid.getOriginalMessage());
        }
        return build(HttpStatus.BAD_REQUEST, "Le corps de la requête n'est pas un JSON valide");
    }

    /** Tri sur un champ qui n'existe pas, par exemple GET /api/books?sort=prix. */
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErreurApi> handleUnknownSortProperty(PropertyReferenceException ex) {
        return build(HttpStatus.BAD_REQUEST, "Paramètre invalide : sort (champ inconnu : " + ex.getPropertyName() + ")");
    }

    /** Paramètre d'URL du mauvais type, par exemple /api/books/abc ou ?themeId=abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurApi> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + ex.getName());
    }

    /**
     * Toute autre erreur. Les erreurs de Spring qui portent déjà leur code (route inconnue → 404,
     * méthode non supportée → 405…) le conservent ; le reste devient un 500 générique,
     * détaillé dans les journaux du serveur mais jamais dans la réponse.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurApi> handleUnexpected(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
            return build(status, status.getReasonPhrase());
        }
        log.error("Erreur inattendue", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    /** « publicationYear : » d'après le chemin JSON de l'erreur, ou rien s'il est inconnu. */
    private static String fieldName(ValeurJsonInvalideException ex) {
        return ex.getPath().isEmpty() ? "" : ex.getPath().getLast().getPropertyName() + " : ";
    }

    private ResponseEntity<ErreurApi> build(HttpStatus status, String message) {
        ErreurApi body = new ErreurApi(status.value(), status.getReasonPhrase(), message, Instant.now());
        return ResponseEntity.status(status).body(body);
    }
}
