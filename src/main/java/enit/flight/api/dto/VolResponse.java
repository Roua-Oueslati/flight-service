package enit.flight.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import enit.flight.domain.Vol;

public record VolResponse(UUID id, String numeroVol, int siegesDisponibles, LocalDateTime dateDepart) {

    public VolResponse(Vol v) {
        this(v.getId(), v.getNumeroVol(), v.getSiegesDisponibles(), v.getDateDepart());
    }
}
