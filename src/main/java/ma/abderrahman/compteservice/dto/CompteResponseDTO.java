package ma.abderrahman.compteservice.dto;

import ma.abderrahman.compteservice.enums.TypeCompte;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CompteResponseDTO(
        String id,
        LocalDateTime dateCreation,
        BigDecimal solde,
        String devise,
        TypeCompte type
) {
}
