package ma.abderrahman.compteservice.config;

import lombok.RequiredArgsConstructor;
import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Insere quelques comptes de demonstration au demarrage (sauf pendant les tests). */
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CompteRepository compteRepository;

    @Override
    public void run(String... args) {
        compteRepository.saveAll(List.of(
                compte("12000.00", "MAD", TypeCompte.COURANT),
                compte("45000.50", "MAD", TypeCompte.EPARGNE),
                compte("800.00", "EUR", TypeCompte.COURANT),
                compte("2500.75", "USD", TypeCompte.EPARGNE)
        ));
    }

    private Compte compte(String solde, String devise, TypeCompte type) {
        return Compte.builder().solde(new BigDecimal(solde)).devise(devise).type(type).build();
    }
}
