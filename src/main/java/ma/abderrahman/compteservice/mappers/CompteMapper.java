package ma.abderrahman.compteservice.mappers;

import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.entities.Compte;
import org.springframework.stereotype.Component;

@Component
public class CompteMapper {

    public Compte toEntity(CompteRequestDTO dto) {
        Compte compte = new Compte();
        updateEntity(dto, compte);
        return compte;
    }

    public void updateEntity(CompteRequestDTO dto, Compte compte) {
        compte.setSolde(dto.solde());
        compte.setDevise(dto.devise());
        compte.setType(dto.type());
    }

    public CompteResponseDTO toResponse(Compte compte) {
        return new CompteResponseDTO(
                compte.getId(),
                compte.getDateCreation(),
                compte.getSolde(),
                compte.getDevise(),
                compte.getType()
        );
    }
}
