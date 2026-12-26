package ma.abderrahman.compteservice.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.service.CompteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/comptes")
@RequiredArgsConstructor
@Tag(name = "Comptes", description = "Gestion des comptes bancaires")
public class CompteRestController {

    private final CompteService compteService;

    @GetMapping
    @Operation(summary = "Lister les comptes, avec un filtre optionnel par type")
    public List<CompteResponseDTO> lister(@RequestParam(name = "type", required = false) TypeCompte type) {
        return type == null ? compteService.listerComptes() : compteService.listerComptesParType(type);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un compte")
    public CompteResponseDTO consulter(@PathVariable("id") String id) {
        return compteService.consulterCompte(id);
    }

    @PostMapping
    @Operation(summary = "Creer un compte")
    public ResponseEntity<CompteResponseDTO> creer(@Valid @RequestBody CompteRequestDTO request) {
        CompteResponseDTO compte = compteService.creerCompte(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(compte.id()).toUri();
        return ResponseEntity.created(location).body(compte);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un compte")
    public CompteResponseDTO modifier(@PathVariable("id") String id, @Valid @RequestBody CompteRequestDTO request) {
        return compteService.modifierCompte(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un compte")
    public ResponseEntity<Void> supprimer(@PathVariable("id") String id) {
        compteService.supprimerCompte(id);
        return ResponseEntity.noContent().build();
    }
}
