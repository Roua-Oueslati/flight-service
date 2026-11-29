package enit.flight.api.exceptionsmappers;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import com.fasterxml.jackson.core.JsonProcessingException;

import enit.flight.api.dto.ErrorResponse;
import enit.flight.exceptions.EntityAlreadyExistsException;
import enit.flight.exceptions.EntityNotFoundException;
import enit.flight.exceptions.InvalidDataException;


public class ExceptionMappers {

    private static final Logger LOG = Logger.getLogger(ExceptionMappers.class);

    private static Response build(Response.Status status, String message, UriInfo uriInfo) {
        return build(status.getStatusCode(), status.getReasonPhrase(), message, uriInfo);
    }

    private static Response build(int code, String type, String message, UriInfo uriInfo) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now().toString(), code, type, message,
                uriInfo.getPath());
        return Response.status(code).entity(body).type(MediaType.APPLICATION_JSON).build();
    }

    // 404
    @ServerExceptionMapper
    public Response notFound(EntityNotFoundException e, UriInfo uriInfo) {
        return build(Response.Status.NOT_FOUND, e.getMessage(), uriInfo);
    }

    // 409
    @ServerExceptionMapper
    public Response conflict(EntityAlreadyExistsException e, UriInfo uriInfo) {
        return build(Response.Status.CONFLICT, e.getMessage(), uriInfo);
    }

    // 400 : UUID mal forme, page/size/sort invalides
    @ServerExceptionMapper
    public Response invalidData(InvalidDataException e, UriInfo uriInfo) {
        return build(Response.Status.BAD_REQUEST, e.getMessage(), uriInfo);
    }

    // 400 : champ manquant, nombre de sieges negatif...
    @ServerExceptionMapper
    public Response validation(ConstraintViolationException e, UriInfo uriInfo) {
        String champs = e.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .sorted()
                .collect(Collectors.joining(" ; "));
        return build(Response.Status.BAD_REQUEST, "Données invalides (" + champs + ")", uriInfo);
    }

    // 400 : corps JSON illisible
    @ServerExceptionMapper
    public Response unreadable(JsonProcessingException e, UriInfo uriInfo) {
        return build(Response.Status.BAD_REQUEST, "Corps de requête illisible", uriInfo);
    }

    // 404 (URI inconnue), 405, 406, 415... et erreurs imprevues (500, message neutre)
    @ServerExceptionMapper
    public Response other(Exception e, UriInfo uriInfo) {
        if (e instanceof WebApplicationException w) {
            int code = w.getResponse().getStatus();
            String message = switch (code) {
                case 404 -> "Ressource introuvable";
                case 405 -> "Méthode HTTP non autorisée sur cette URI";
                case 406 -> "Format de réponse non supporté (JSON)";
                case 415 -> "Format envoyé non supporté (JSON)";
                case 400 -> "Requête invalide";
                default -> "Erreur";
            };
            String type = Response.Status.fromStatusCode(code) != null
                    ? Response.Status.fromStatusCode(code).getReasonPhrase()
                    : "Erreur";
            return build(code, type, message, uriInfo);
        }
        LOG.error("Erreur inattendue sur " + uriInfo.getPath(), e); // detail dans les logs seulement
        return build(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", uriInfo);
    }
}
