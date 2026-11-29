package enit.flight.api.dto;

import java.util.UUID;

import enit.flight.domain.Vol;

public record VolResponse(UUID id, String numeroVol, int siegesDisponibles) {

    public VolResponse(Vol v) {
        this(v.getId(), v.getNumeroVol(), v.getSiegesDisponibles());
    }
}
