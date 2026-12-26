package ma.abderrahman.compteservice.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.service.CompteService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CompteGraphQLController {

    private final CompteService compteService;

    @QueryMapping
    public List<CompteResponseDTO> comptes() {
        return compteService.listerComptes();
    }

    @QueryMapping
    public List<CompteResponseDTO> comptesByType(@Argument("type") TypeCompte type) {
        return compteService.listerComptesParType(type);
    }

    @QueryMapping
    public CompteResponseDTO compteById(@Argument("id") String id) {
        return compteService.consulterCompte(id);
    }

    @MutationMapping
    public CompteResponseDTO addCompte(@Valid @Argument("compte") CompteRequestDTO compte) {
        return compteService.creerCompte(compte);
    }

    @MutationMapping
    public CompteResponseDTO updateCompte(@Argument("id") String id,
                                          @Valid @Argument("compte") CompteRequestDTO compte) {
        return compteService.modifierCompte(id, compte);
    }

    @MutationMapping
    public boolean deleteCompte(@Argument("id") String id) {
        compteService.supprimerCompte(id);
        return true;
    }
}
