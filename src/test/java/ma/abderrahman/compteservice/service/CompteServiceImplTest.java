package ma.abderrahman.compteservice.service;

import ma.abderrahman.compteservice.dto.CompteRequestDTO;
import ma.abderrahman.compteservice.dto.CompteResponseDTO;
import ma.abderrahman.compteservice.entities.Compte;
import ma.abderrahman.compteservice.enums.TypeCompte;
import ma.abderrahman.compteservice.exceptions.CompteNotFoundException;
import ma.abderrahman.compteservice.mappers.CompteMapper;
import ma.abderrahman.compteservice.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompteServiceImplTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2026, 1, 15, 10, 30);

    @Mock
    private CompteRepository compteRepository;

    private CompteService compteService;

    @BeforeEach
    void setUp() {
        compteService = new CompteServiceImpl(compteRepository, new CompteMapper());
    }

    @Test
    void consulteUnCompteExistant() {
        when(compteRepository.findById("c1")).thenReturn(Optional.of(compteExistant()));

        assertThat(compteService.consulterCompte("c1")).isEqualTo(
                new CompteResponseDTO("c1", DATE, new BigDecimal("100"), "MAD", TypeCompte.COURANT));
    }

    @Test
    void modifieUnCompteSansChangerIdNiDate() {
        when(compteRepository.findById("c1")).thenReturn(Optional.of(compteExistant()));
        when(compteRepository.save(any(Compte.class))).thenAnswer(appel -> appel.getArgument(0));

        CompteResponseDTO modifie = compteService.modifierCompte("c1",
                new CompteRequestDTO(new BigDecimal("900"), "EUR", TypeCompte.EPARGNE));

        assertThat(modifie).isEqualTo(
                new CompteResponseDTO("c1", DATE, new BigDecimal("900"), "EUR", TypeCompte.EPARGNE));
    }

    @Test
    void refuseDeSupprimerUnCompteInexistant() {
        when(compteRepository.findById("inconnu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> compteService.supprimerCompte("inconnu"))
                .isInstanceOf(CompteNotFoundException.class)
                .hasMessageContaining("inconnu");
        verify(compteRepository, never()).delete(any());
    }

    private Compte compteExistant() {
        return new Compte("c1", DATE, new BigDecimal("100"), "MAD", TypeCompte.COURANT);
    }
}
