package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    private Projet nouveauProjet(Long id, String sujet) {
        Projet projet = new Projet();
        projet.setId(id);
        projet.setSujet(sujet);
        return projet;
    }

    @Test
    void addProjet_doitSauvegarder() {
        Projet projet = nouveauProjet(null, "Application RH");
        when(projetRepository.save(projet)).thenReturn(projet);

        Projet result = projetService.addProjet(projet);

        assertThat(result.getSujet()).isEqualTo("Application RH");
        verify(projetRepository).save(projet);
    }

    @Test
    void updateProjet_doitSauvegarder() {
        Projet projet = nouveauProjet(1L, "Application RH v2");
        when(projetRepository.save(projet)).thenReturn(projet);

        assertThat(projetService.updateProjet(projet)).isSameAs(projet);
    }

    @Test
    void deleteProjet_doitAppelerDeleteById() {
        projetService.deleteProjet(4L);

        verify(projetRepository).deleteById(4L);
    }

    @Test
    void getProjetById_existant() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(nouveauProjet(1L, "ERP")));

        assertThat(projetService.getProjetById(1L).getSujet()).isEqualTo("ERP");
    }

    @Test
    void getProjetById_inexistant_retourneNull() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(projetService.getProjetById(99L)).isNull();
    }

    @Test
    void getAllProjets_doitRetournerLaListe() {
        when(projetRepository.findAll()).thenReturn(List.of(nouveauProjet(1L, "A"), nouveauProjet(2L, "B"), nouveauProjet(3L, "C")));

        assertThat(projetService.getAllProjets()).hasSize(3);
    }
}
