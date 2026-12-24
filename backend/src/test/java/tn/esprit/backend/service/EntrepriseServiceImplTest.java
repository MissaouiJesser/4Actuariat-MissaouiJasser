package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise_doitSauvegarder() {
        Entreprise e = new Entreprise();
        e.setNom("Esprit");
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise result = entrepriseService.addEntreprise(e);

        assertThat(result.getNom()).isEqualTo("Esprit");
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_doitSauvegarder() {
        Entreprise e = new Entreprise();
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertThat(entrepriseService.updateEntreprise(e)).isSameAs(e);
    }

    @Test
    void getAllEntreprises_doitRetournerLaListe() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));

        assertThat(entrepriseService.getAllEntreprises()).hasSize(2);
    }

    @Test
    void getEntrepriseById_existant() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));

        assertThat(entrepriseService.getEntrepriseById(1L).getId()).isEqualTo(1L);
    }

    @Test
    void getEntrepriseById_inexistant_retourneNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(entrepriseService.getEntrepriseById(99L)).isNull();
    }

    @Test
    void deleteEntreprise_doitAppelerDeleteById() {
        entrepriseService.deleteEntreprise(5L);

        verify(entrepriseRepository).deleteById(5L);
    }
}
