package enit.flight.api.dto;

import java.time.LocalDateTime;

import javax.validation.constraints.Future;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;

public record VolRequest(

        @NotBlank(message = "Le numéro de vol est obligatoire")
        @Size(max = 20, message = "Le numéro de vol ne doit pas dépasser 20 caractères")
        @Pattern(regexp = "^[A-Za-z0-9-]*$",
                message = "Le numéro de vol ne peut contenir que des lettres, des chiffres et des tirets")
        String numeroVol,

        @NotNull(message = "Le nombre de sièges disponibles est obligatoire")
        @PositiveOrZero(message = "Le nombre de sièges disponibles ne peut pas être négatif")
        @Max(value = 1000, message = "Le nombre de sièges disponibles ne peut pas dépasser 1000")
        Integer siegesDisponibles,

        @NotNull(message = "La date de départ est obligatoire")
        @Future(message = "La date de départ doit être dans le futur")
        LocalDateTime dateDepart) {
}