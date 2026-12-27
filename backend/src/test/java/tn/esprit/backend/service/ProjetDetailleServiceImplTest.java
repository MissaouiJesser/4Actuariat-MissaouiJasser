package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille nouveauDetail(Long id, String technologie) {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setId(id);
        detail.setDescription("Description " + technologie);
        detail.setTechnologie(technologie);
        detail.setCoutProvisoire(15000.0);
        detail.setDateDebut(LocalDate.of(2026, 1, 15));
        return detail;
    }

    @Test
    void addProjetDetaille_doitSauvegarder() {
        ProjetDetaille detail = nouveauDetail(null, "Spring Boot");
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille result = projetDetailleService.addProjetDetaille(detail);

        assertThat(result.getTechnologie()).isEqualTo("Spring Boot");
        assertThat(result.getCoutProvisoire()).isEqualTo(15000.0);
        verify(projetDetailleRepository).save(detail);
    }

    @Test
    void updateProjetDetaille_doitSauvegarder() {
        ProjetDetaille detail = nouveauDetail(1L, "Angular");
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertThat(projetDetailleService.updateProjetDetaille(detail)).isSameAs(detail);
    }

    @Test
    void deleteProjetDetaille_doitAppelerDeleteById() {
        projetDetailleService.deleteProjetDetaille(6L);

        verify(projetDetailleRepository).deleteById(6L);
    }

    @Test
    void getProjetDetailleById_existant() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(nouveauDetail(1L, "Docker")));

        assertThat(projetDetailleService.getProjetDetailleById(1L).getTechnologie()).isEqualTo("Docker");
    }

    @Test
    void getProjetDetailleById_inexistant_retourneNull() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(projetDetailleService.getProjetDetailleById(99L)).isNull();
    }

    @Test
    void getAllProjetsDetailles_doitRetournerLaListe() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(nouveauDetail(1L, "A"), nouveauDetail(2L, "B")));

        assertThat(projetDetailleService.getAllProjetsDetailles()).hasSize(2);
    }

    @Test
    void getProjetDetaillesByProjet_doitFiltrerParProjet() {
        when(projetDetailleRepository.findByProjetId(8L)).thenReturn(List.of(nouveauDetail(1L, "Kubernetes")));

        List<ProjetDetaille> result = projetDetailleService.getProjetDetaillesByProjet(8L);

        assertThat(result).hasSize(1);
        verify(projetDetailleRepository).findByProjetId(8L);
    }

    @Test
    void assignProjetDetailleToProjet_doitLierLeProjet() {
        ProjetDetaille detail = nouveauDetail(1L, "Jenkins");
        Projet projet = new Projet();
        projet.setId(20L);
        projet.setSujet("CI/CD");
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 20L);

        assertThat(result.getProjet()).isSameAs(projet);
        verify(projetDetailleRepository).save(detail);
    }
}
