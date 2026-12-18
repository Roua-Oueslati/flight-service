package enit.flight.api;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import enit.flight.api.dto.PageResponse;
import enit.flight.api.dto.VolRequest;
import enit.flight.api.dto.VolResponse;
import enit.flight.domain.Vol;
import enit.flight.exceptions.EntityAlreadyExistsException;
import enit.flight.exceptions.EntityNotFoundException;
import enit.flight.exceptions.InvalidDataException;
import enit.flight.exceptions.ServiceIndisponibleException;
import enit.flight.service.SimulationService;
import enit.flight.service.VolService;

@Path("/api/vols")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Vols", description = "Gestion du catalogue des vols (service fournisseur de vols simulé)")
public class VolResource {

    @Inject
    VolService volService;

    @Inject
    SimulationService simulation;

    @Context
    UriInfo uriInfo;

    @Context
    HttpHeaders headers;

    @POST
    @Operation(summary = "Ajouter un vol")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Vol créé (en-tête Location)",
                    content = @Content(schema = @Schema(implementation = VolResponse.class))),
            @APIResponse(responseCode = "400", description = "Données invalides"),
            @APIResponse(responseCode = "409", description = "Numéro de vol déjà utilisé"),
            @APIResponse(responseCode = "503", description = "Service indisponible")
    })
    public Response ajouter(@Valid VolRequest req) throws EntityAlreadyExistsException, ServiceIndisponibleException {
        simulation.appliquer(headers);
        Vol vol = volService.creer(req);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(vol.getId().toString()).build())
                .entity(new VolResponse(vol)).build();                   // 201 + Location
    }

    @GET
    @Operation(summary = "Lister les vols (paginé)",
            description = "page commence à 0, size (max 100), sort = champ ou champ,asc|desc (ex. numeroVol,asc), "
                    + "date = filtre sur le jour de départ (AAAA-MM-JJ)")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Page de vols"),
            @APIResponse(responseCode = "400", description = "page, size, sort ou date invalide"),
            @APIResponse(responseCode = "503", description = "Service indisponible")
    })
    public PageResponse<VolResponse> lister(
            @Parameter(description = "Jour de départ, format AAAA-MM-JJ", example = "2027-01-15")
            @QueryParam("date") String date,
            @Parameter(description = "Numéro de page, à partir de 0")
            @QueryParam("page") @DefaultValue("0") String page,
            @Parameter(description = "Nombre de vols par page (maximum 100)")
            @QueryParam("size") @DefaultValue("10") String size,
            @Parameter(description = "Tri : numeroVol, siegesDisponibles, dateDepart ou id, puis asc ou desc")
            @QueryParam("sort") @DefaultValue("numeroVol,asc") String sort)
            throws InvalidDataException, ServiceIndisponibleException {
        simulation.appliquer(headers);
        return volService.lister(page, size, sort, date);
    }

    @GET
    @Path("/{volId}")
    @Operation(summary = "Consulter un vol")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Le vol",
                    content = @Content(schema = @Schema(implementation = VolResponse.class))),
            @APIResponse(responseCode = "400", description = "Identifiant invalide"),
            @APIResponse(responseCode = "404", description = "Vol introuvable"),
            @APIResponse(responseCode = "503", description = "Service indisponible")
    })
    public VolResponse consulter(@PathParam("volId") String volId)
            throws EntityNotFoundException, InvalidDataException, ServiceIndisponibleException {
        simulation.appliquer(headers);
        return new VolResponse(volService.consulter(volId));
    }

    @PUT
    @Path("/{volId}")
    @Operation(summary = "Modifier un vol")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Vol modifié",
                    content = @Content(schema = @Schema(implementation = VolResponse.class))),
            @APIResponse(responseCode = "400", description = "Données invalides ou identifiant invalide"),
            @APIResponse(responseCode = "404", description = "Vol introuvable"),
            @APIResponse(responseCode = "409", description = "Numéro de vol déjà utilisé"),
            @APIResponse(responseCode = "503", description = "Service indisponible")
    })
    public VolResponse modifier(@PathParam("volId") String volId, @Valid VolRequest req)
            throws EntityNotFoundException, InvalidDataException, EntityAlreadyExistsException,
            ServiceIndisponibleException {
        simulation.appliquer(headers);
        return new VolResponse(volService.modifier(volId, req));
    }

    @DELETE
    @Path("/{volId}")
    @Operation(summary = "Supprimer un vol")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Vol supprimé"),
            @APIResponse(responseCode = "400", description = "Identifiant invalide"),
            @APIResponse(responseCode = "404", description = "Vol introuvable"),
            @APIResponse(responseCode = "503", description = "Service indisponible")
    })
    public Response supprimer(@PathParam("volId") String volId)
            throws EntityNotFoundException, InvalidDataException, ServiceIndisponibleException {
        simulation.appliquer(headers);
        volService.supprimer(volId);
        return Response.noContent().build();                             // 204
    }
}