package ma.abderrahman.compteservice.repositories;

import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CompteRepositoryTest {

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreUnCompteAvecIdEtDateGeneres() {
        Compte compte = persister("1500.00", TypeCompte.COURANT);

        Compte relu = compteRepository.findById(compte.getId()).orElseThrow();

        assertThat(relu.getId()).isNotBlank();
        assertThat(relu.getDateCreation()).isNotNull();
        assertThat(relu.getSolde()).isEqualByComparingTo("1500.00");
        assertThat(relu.getDevise()).isEqualTo("MAD");
        assertThat(relu.getType()).isEqualTo(TypeCompte.COURANT);
    }

    @Test
    void modifieLeSoldeDUnCompte() {
        Compte compte = persister("100.00", TypeCompte.COURANT);

        Compte aModifier = compteRepository.findById(compte.getId()).orElseThrow();
        aModifier.setSolde(new BigDecimal("250.00"));
        viderLeContexte();

        assertThat(compteRepository.findById(compte.getId()).orElseThrow().getSolde())
                .isEqualByComparingTo("250.00");
    }

    @Test
    void supprimeUnCompte() {
        Compte compte = persister("100.00", TypeCompte.COURANT);

        compteRepository.deleteById(compte.getId());
        viderLeContexte();

        assertThat(compteRepository.existsById(compte.getId())).isFalse();
    }

    @Test
    void rechercheLesComptesParType() {
        Compte epargne = persister("300.00", TypeCompte.EPARGNE);
        persister("400.00", TypeCompte.COURANT);

        assertThat(compteRepository.findByType(TypeCompte.EPARGNE))
                .extracting(Compte::getId)
                .containsExactly(epargne.getId());
    }

    private Compte persister(String solde, TypeCompte type) {
        Compte compte = compteRepository.save(Compte.builder()
                .solde(new BigDecimal(solde)).devise("MAD").type(type).build());
        viderLeContexte();
        return compte;
    }

    /** Force l'ecriture en base puis vide le cache pour relire les vraies donnees. */
    private void viderLeContexte() {
        entityManager.flush();
        entityManager.clear();
    }
}
