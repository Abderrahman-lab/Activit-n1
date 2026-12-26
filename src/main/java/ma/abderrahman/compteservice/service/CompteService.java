package ma.abderrahman.compteservice.service;

import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.enums.TypeCompte;

import java.util.List;

public interface CompteService {

    List<CompteResponseDTO> listerComptes();

    List<CompteResponseDTO> listerComptesParType(TypeCompte type);

    CompteResponseDTO consulterCompte(String id);

    CompteResponseDTO creerCompte(CompteRequestDTO request);

    CompteResponseDTO modifierCompte(String id, CompteRequestDTO request);

    void supprimerCompte(String id);
}
