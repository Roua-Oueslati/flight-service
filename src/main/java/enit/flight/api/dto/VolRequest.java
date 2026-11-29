package enit.flight.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

public record VolRequest(
        @NotBlank(message = "Le numéro de vol est obligatoire")
        String numeroVol,

        @NotNull(message = "Le nombre de sièges disponibles est obligatoire")
        @PositiveOrZero(message = "Le nombre de sièges disponibles ne peut pas être négatif")
        Integer siegesDisponibles) {
}
