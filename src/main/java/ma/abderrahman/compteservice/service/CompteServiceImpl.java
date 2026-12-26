package ma.abderrahman.compteservice.service;

import lombok.RequiredArgsConstructor;
import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.exceptions.CompteNotFoundException;
import ma.abderrahman.compteservice.mappers.CompteMapper;
import ma.abderrahman.compteservice.repositories.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CompteServiceImpl implements CompteService {

    private final CompteRepository compteRepository;
    private final CompteMapper compteMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CompteResponseDTO> listerComptes() {
        return compteRepository.findAll().stream().map(compteMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteResponseDTO> listerComptesParType(TypeCompte type) {
        return compteRepository.findByType(type).stream().map(compteMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompteResponseDTO consulterCompte(String id) {
        return compteMapper.toResponse(chercherCompte(id));
    }

    @Override
    public CompteResponseDTO creerCompte(CompteRequestDTO request) {
        Compte compte = compteRepository.save(compteMapper.toEntity(request));
        return compteMapper.toResponse(compte);
    }

    @Override
    public CompteResponseDTO modifierCompte(String id, CompteRequestDTO request) {
        Compte compte = chercherCompte(id);
        compteMapper.updateEntity(request, compte);
        return compteMapper.toResponse(compteRepository.save(compte));
    }

    @Override
    public void supprimerCompte(String id) {
        compteRepository.delete(chercherCompte(id));
    }

    private Compte chercherCompte(String id) {
        return compteRepository.findById(id).orElseThrow(() -> new CompteNotFoundException(id));
    }
}
