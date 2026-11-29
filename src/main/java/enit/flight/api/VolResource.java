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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.core.Context;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import enit.flight.api.dto.PageResponse;
import enit.flight.api.dto.VolRequest;
import enit.flight.api.dto.VolResponse;
import enit.flight.domain.Vol;
import enit.flight.exceptions.EntityAlreadyExistsException;
import enit.flight.exceptions.EntityNotFoundException;
import enit.flight.exceptions.InvalidDataException;
import enit.flight.service.VolService;

@Path("/api/vols")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Vols", description = "Gestion du catalogue des vols")
public class VolResource {

    @Inject
    VolService volService;

    @Context
    UriInfo uriInfo;

    @POST
    @Operation(summary = "Ajouter un vol")
    public Response ajouter(@Valid VolRequest req) throws EntityAlreadyExistsException {
        Vol vol = volService.creer(req);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(vol.getId().toString()).build())
                .entity(new VolResponse(vol)).build(); 
    }

    @GET
    @Operation(summary = "Lister les vols (paginé)",
            description = "page commence à 0, size (max 100), sort = champ ou champ,asc|desc (ex. numeroVol,asc)")
    public PageResponse<VolResponse> lister(
            @QueryParam("page") @DefaultValue("0") String page,
            @QueryParam("size") @DefaultValue("10") String size,
            @QueryParam("sort") @DefaultValue("numeroVol,asc") String sort) throws InvalidDataException {
        return volService.lister(page, size, sort);
    }

    @GET
    @Path("/{volId}")
    @Operation(summary = "Consulter un vol")
    public VolResponse consulter(@PathParam("volId") String volId)
            throws EntityNotFoundException, InvalidDataException {
        return new VolResponse(volService.consulter(volId));
    }

    @PUT
    @Path("/{volId}")
    @Operation(summary = "Modifier un vol")
    public VolResponse modifier(@PathParam("volId") String volId, @Valid VolRequest req)
            throws EntityNotFoundException, InvalidDataException, EntityAlreadyExistsException {
        return new VolResponse(volService.modifier(volId, req));
    }

    @DELETE
    @Path("/{volId}")
    @Operation(summary = "Supprimer un vol")
    public Response supprimer(@PathParam("volId") String volId) throws EntityNotFoundException, InvalidDataException {
        volService.supprimer(volId);
        return Response.noContent().build(); 
    }
}
