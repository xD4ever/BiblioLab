package fr.cours.bibliolab_api.dto;

import java.time.Instant;

/** Format d'erreur du contrat : { status, error, message, timestamp }. */
public record ErreurApi(int status, String error, String message, Instant timestamp) {
}
