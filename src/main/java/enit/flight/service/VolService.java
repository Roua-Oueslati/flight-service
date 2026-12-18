package enit.flight.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jboss.logging.Logger;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import enit.flight.api.dto.PageResponse;
import enit.flight.api.dto.VolRequest;
import enit.flight.api.dto.VolResponse;
import enit.flight.domain.Vol;
import enit.flight.exceptions.EntityAlreadyExistsException;
import enit.flight.exceptions.EntityNotFoundException;
import enit.flight.exceptions.InvalidDataException;
import enit.flight.repository.VolRepository;

@ApplicationScoped
public class VolService {

    private static final Logger LOG = Logger.getLogger(VolService.class);
    public static final int TAILLE_MAX = 100;

    private static final Map<String, String> CHAMPS_TRI = Map.of(
            "numeroVol", "numeroVol",
            "siegesDisponibles", "siegesDisponibles",
            "dateDepart", "dateDepart",
            "id", "id");

    @Inject
    VolRepository repo;

    public Vol creer(VolRequest req) throws EntityAlreadyExistsException {
        if (repo.existsByNumeroVol(req.numeroVol())) {
            throw new EntityAlreadyExistsException("Le vol " + req.numeroVol() + " existe déjà");
        }
        Vol vol = repo.insert(new Vol(UUID.randomUUID(), req.numeroVol(), req.siegesDisponibles(), req.dateDepart()));
        LOG.infof("Vol cree : %s (id=%s, sieges=%d)", vol.getNumeroVol(), vol.getId(), vol.getSiegesDisponibles());
        return vol;    }

    public Vol consulter(String volId) throws EntityNotFoundException, InvalidDataException {
        return repo.findById(parseId(volId)).orElseThrow(() -> new EntityNotFoundException("Vol introuvable"));
    }

    public PageResponse<VolResponse> lister(String pageStr, String sizeStr, String sort, String dateStr)
            throws InvalidDataException {
        LocalDateTime debut = null;
        LocalDateTime fin = null;
        if (dateStr != null && !dateStr.isBlank()) {
            try {
                debut = LocalDate.parse(dateStr.trim()).atStartOfDay();   // 2027-01-15 -> 2027-01-15T00:00
                fin = debut.plusDays(1);                                   // jusqu'au lendemain 00:00
            } catch (DateTimeParseException e) {
                throw new InvalidDataException("Date invalide (format AAAA-MM-JJ)");
            }
        }
        int page = parseEntier(pageStr, "page");
        int size = parseEntier(sizeStr, "size");
        if (page < 0) {
            throw new InvalidDataException("page doit être supérieur ou égal à 0");
        }
        if (size < 1) {
            throw new InvalidDataException("size doit être supérieur ou égal à 1");
        }
        size = Math.min(size, TAILLE_MAX); 

        String[] morceaux = sort.split(",");
        String champ = CHAMPS_TRI.get(morceaux[0].trim());
        if (champ == null) {
            throw new InvalidDataException("Champ de tri invalide (numeroVol, siegesDisponibles, dateDepart ou id)");        }
        boolean croissant = true;
        if (morceaux.length > 1) {
            String sens = morceaux[1].trim().toLowerCase();
            if (!sens.equals("asc") && !sens.equals("desc")) {
                throw new InvalidDataException("Sens de tri invalide (asc ou desc)");
            }
            croissant = sens.equals("asc");
        }

        List<VolResponse> contenu = repo.findPage(debut, fin, page, size, champ, croissant).stream().map(VolResponse::new).toList();
        long total = repo.count(debut, fin);
        int totalPages = (int) Math.ceil((double) total / size);
        return new PageResponse<>(contenu, page, size, total, totalPages);
    }

    public Vol modifier(String volId, VolRequest req)
            throws EntityNotFoundException, InvalidDataException, EntityAlreadyExistsException {
        UUID id = parseId(volId);
        Vol vol = repo.findById(id).orElseThrow(() -> new EntityNotFoundException("Vol introuvable"));
        if (repo.existsByNumeroVolAndIdNot(req.numeroVol(), id)) {
            throw new EntityAlreadyExistsException("Le vol " + req.numeroVol() + " existe déjà");
        }
        vol.setNumeroVol(req.numeroVol());
        vol.setSiegesDisponibles(req.siegesDisponibles());
        vol.setDateDepart(req.dateDepart());
        Vol modifie = repo.update(vol);
        LOG.infof("Vol modifie : %s (id=%s, sieges=%d)", modifie.getNumeroVol(), modifie.getId(),
                modifie.getSiegesDisponibles());
        return modifie;    }

    public void supprimer(String volId) throws EntityNotFoundException, InvalidDataException {
        Vol vol = repo.findById(parseId(volId)).orElseThrow(() -> new EntityNotFoundException("Vol introuvable"));
        repo.delete(vol);
        LOG.infof("Vol supprime : %s (id=%s)", vol.getNumeroVol(), vol.getId());
    }

    private UUID parseId(String id) throws InvalidDataException {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Identifiant invalide");
        }
    }

    private int parseEntier(String valeur, String nom) throws InvalidDataException {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            throw new InvalidDataException(nom + " doit être un nombre entier");
        }
    }
}
