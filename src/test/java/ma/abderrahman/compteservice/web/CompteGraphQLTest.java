package ma.abderrahman.compteservice.web;

import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureGraphQlTester
@ActiveProfiles("test")
class CompteGraphQLTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private CompteRepository compteRepository;

    private String id;

    @BeforeEach
    void setUp() {
        compteRepository.deleteAll();
        id = compteRepository.save(Compte.builder()
                .solde(new BigDecimal("1000")).devise("MAD").type(TypeCompte.COURANT).build()).getId();
    }

    @Test
    void interrogeLesComptes() {
        graphQlTester.document("{ comptes { id } comptesByType(type: EPARGNE) { id } }").execute()
                .path("comptes[*].id").entityList(String.class).containsExactly(id)
                .path("comptesByType").entityList(Object.class).hasSize(0);
        graphQlTester.document("query($id: ID!) { compteById(id: $id) { dateCreation solde devise type } }")
                .variable("id", id).execute()
                .path("compteById.dateCreation").hasValue()
                .path("compteById.solde").entity(Double.class).isEqualTo(1000.0)
                .path("compteById.type").entity(TypeCompte.class).isEqualTo(TypeCompte.COURANT);
    }

    @Test
    void ajouteModifieEtSupprimeUnCompte() {
        String nouvelId = graphQlTester.document("""
                        mutation { addCompte(compte: {solde: 200.5, devise: "EUR", type: EPARGNE}) { id } }""")
                .execute().path("addCompte.id").entity(String.class).get();
        assertThat(compteRepository.findById(nouvelId).orElseThrow().getSolde()).isEqualByComparingTo("200.5");

        graphQlTester.document("""
                        mutation($id: ID!) {
                            updateCompte(id: $id, compte: {solde: 300, devise: "USD", type: COURANT}) { devise }
                        }""")
                .variable("id", nouvelId).execute()
                .path("updateCompte.devise").entity(String.class).isEqualTo("USD");

        graphQlTester.document("mutation($id: ID!) { deleteCompte(id: $id) }")
                .variable("id", nouvelId).execute()
                .path("deleteCompte").entity(Boolean.class).isEqualTo(true);
        assertThat(compteRepository.existsById(nouvelId)).isFalse();
    }

    @Test
    void signaleUnCompteInexistant() {
        graphQlTester.document("{ compteById(id: \"inconnu\") { id } }").execute()
                .errors().satisfy(erreurs -> {
                    assertThat(erreurs).hasSize(1);
                    assertThat(erreurs.get(0).getErrorType()).isEqualTo(ErrorType.NOT_FOUND);
                    assertThat(erreurs.get(0).getMessage()).isEqualTo("Compte introuvable : inconnu");
                });
    }

    @Test
    void refuseUnCompteInvalide() {
        graphQlTester.document("""
                        mutation { addCompte(compte: {solde: -1, devise: "MAD", type: COURANT}) { id } }""")
                .execute()
                .errors().satisfy(erreurs -> {
                    assertThat(erreurs).hasSize(1);
                    assertThat(erreurs.get(0).getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
                    assertThat(erreurs.get(0).getMessage()).isEqualTo("Le solde ne peut pas etre negatif");
                });
    }
}
