package ma.abderrahman.compteservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import ma.abderrahman.compteservice.enums.TypeCompte;

import java.math.BigDecimal;

public record CompteRequestDTO(
        @NotNull(message = "Le solde est obligatoire")
        @PositiveOrZero(message = "Le solde ne peut pas etre negatif")
        BigDecimal solde,

        @NotNull(message = "La devise est obligatoire")
        @Pattern(regexp = "[A-Z]{3}", message = "La devise doit etre un code de 3 lettres majuscules")
        String devise,

        @NotNull(message = "Le type de compte est obligatoire")
        TypeCompte type
) {
}
