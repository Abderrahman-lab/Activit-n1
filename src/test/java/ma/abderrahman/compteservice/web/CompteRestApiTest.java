package ma.abderrahman.compteservice.web;

import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Teste l'API REST, l'API Spring Data REST et la documentation OpenAPI. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CompteRestApiTest {

    @Autowired
    private MockMvc mockMvc;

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
    void listeEtFiltreLesComptes() throws Exception {
        mockMvc.perform(get("/api/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(get("/api/comptes").param("type", "EPARGNE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void creeUnCompte() throws Exception {
        mockMvc.perform(post("/api/comptes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"solde": 500, "devise": "EUR", "type": "EPARGNE"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("http://localhost/api/comptes/")))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.dateCreation").isNotEmpty())
                .andExpect(jsonPath("$.devise").value("EUR"));
        assertThat(compteRepository.count()).isEqualTo(2);
    }

    @Test
    void refuseUnCompteInvalide() throws Exception {
        String invalide = """
                {"solde": -5, "devise": "EUR", "type": "EPARGNE"}""";
        mockMvc.perform(post("/api/comptes").contentType(MediaType.APPLICATION_JSON).content(invalide))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/data-rest/comptes").contentType(MediaType.APPLICATION_JSON).content(invalide))
                .andExpect(status().isBadRequest());
        assertThat(compteRepository.count()).isEqualTo(1);
    }

    @Test
    void modifiePuisSupprimeUnCompte() throws Exception {
        mockMvc.perform(put("/api/comptes/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"solde": 750, "devise": "MAD", "type": "EPARGNE"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(750))
                .andExpect(jsonPath("$.dateCreation").isNotEmpty());
        mockMvc.perform(delete("/api/comptes/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/comptes/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Compte introuvable : " + id));
    }

    @Test
    void springDataRestAppliqueLesProjections() throws Exception {
        mockMvc.perform(get("/data-rest/comptes/{id}", id).param("projection", "resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.type").value("COURANT"))
                .andExpect(jsonPath("$.solde").doesNotExist());
        mockMvc.perform(get("/data-rest/comptes").param("projection", "solde"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.comptes[0].solde").value(1000))
                .andExpect(jsonPath("$._embedded.comptes[0].devise").value("MAD"))
                .andExpect(jsonPath("$._embedded.comptes[0].type").doesNotExist());
    }

    @Test
    void springDataRestExposeLaRechercheParType() throws Exception {
        mockMvc.perform(get("/data-rest/comptes/search/byType").param("type", "COURANT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.comptes", hasSize(1)));
    }

    @Test
    void genereLaDocumentationOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Compte Service API"))
                .andExpect(jsonPath("$.paths['/api/comptes'].post").exists())
                .andExpect(jsonPath("$.paths['/api/comptes/{id}'].put").exists());
    }
}
