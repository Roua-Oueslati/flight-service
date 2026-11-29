package enit.flight.api.dto;

/** Format d'erreur commun : date, code HTTP, type d'erreur, message, URI appelee. */
public record ErrorResponse(String date, int code, String type, String message, String uri) {
}
