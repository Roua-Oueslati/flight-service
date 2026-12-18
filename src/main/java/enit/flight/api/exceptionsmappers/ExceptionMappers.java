package enit.flight.api.exceptionsmappers;

import java.net.ConnectException;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.time.LocalDateTime;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.hibernate.exception.JDBCConnectionException;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import com.fasterxml.jackson.core.JsonProcessingException;

import enit.flight.api.dto.ErrorResponse;
import enit.flight.exceptions.EntityAlreadyExistsException;
import enit.flight.exceptions.EntityNotFoundException;
import enit.flight.exceptions.InvalidDataException;
import enit.flight.exceptions.ServiceIndisponibleException;

/**
 * Gestionnaire global : chaque erreur est transformee en reponse propre
 * (date, code HTTP, type d'erreur, message, URI appelee). Jamais d'erreur technique brute.
 */
public class ExceptionMappers {

    private static final Logger LOG = Logger.getLogger(ExceptionMappers.class);

    private static Response build(Response.Status status, String message, UriInfo uriInfo) {
        return build(status.getStatusCode(), status.getReasonPhrase(), message, uriInfo);
    }

    private static Response build(int code, String type, String message, UriInfo uriInfo) {
        return builder(code, type, message, uriInfo).build();
    }

    private static Response.ResponseBuilder builder(int code, String type, String message, UriInfo uriInfo) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now().toString(), code, type, message,
                uriInfo.getPath());
        return Response.status(code).entity(body).type(MediaType.APPLICATION_JSON);
    }

    // 503 + Retry-After : le client sait qu'il peut reessayer plus tard
    private static Response indisponible(String message, UriInfo uriInfo) {
        return builder(503, "Service Unavailable", message, uriInfo).header("Retry-After", "5").build();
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

    // 503 : panne simulee
    @ServerExceptionMapper
    public Response serviceIndisponible(ServiceIndisponibleException e, UriInfo uriInfo) {
        return indisponible(e.getMessage(), uriInfo);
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

    // 404 (URI inconnue), 405, 406, 415... ; 503 (base indisponible) ; erreurs imprevues (500, message neutre)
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
        // base de donnees injoignable : indisponibilite temporaire, pas une erreur du code
        if (cause(e, ExceptionMappers::estIndisponibiliteBase) != null) {
            LOG.error("Base de donnees indisponible sur " + uriInfo.getPath(), e);
            return indisponible("Service temporairement indisponible, réessayez plus tard", uriInfo);
        }
        LOG.error("Erreur inattendue sur " + uriInfo.getPath(), e); // detail dans les logs seulement
        return build(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", uriInfo);
    }

    // ---------- outils : parcourir la chaine des causes (Quarkus enveloppe les exceptions) ----------
    private static Throwable cause(Throwable e, Predicate<Throwable> test) {
        Throwable t = e;
        for (int i = 0; t != null && i < 15; i++) {
            if (test.test(t)) {
                return t;
            }
            t = t.getCause();
        }
        return null;
    }

    private static boolean estIndisponibiliteBase(Throwable t) {
        if (t instanceof JDBCConnectionException || t instanceof ConnectException
                || t instanceof SQLTransientConnectionException) {
            return true;
        }
        if (t instanceof SQLException s) {
            String etat = s.getSQLState();
            if (etat == null) {
                String m = s.getMessage() == null ? "" : s.getMessage().toLowerCase();
                return m.contains("timeout") || m.contains("connection");
            }
            // 08 = connexion, 53 = ressources insuffisantes, 57P = arret du serveur
            return etat.startsWith("08") || etat.startsWith("53") || etat.startsWith("57P");
        }
        return false;
    }
}