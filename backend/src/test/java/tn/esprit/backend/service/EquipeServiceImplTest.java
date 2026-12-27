package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    private Equipe nouvelleEquipe(Long id, String nom) {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite("DevOps");
        equipe.setProjets(new ArrayList<>());
        return equipe;
    }

    @Test
    void addEquipe_doitSauvegarder() {
        Equipe equipe = nouvelleEquipe(null, "Alpha");
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.addEquipe(equipe);

        assertThat(result.getNom()).isEqualTo("Alpha");
        verify(equipeRepository).save(equipe);
    }

    @Test
    void updateEquipe_doitSauvegarder() {
        Equipe equipe = nouvelleEquipe(1L, "Beta");
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertThat(equipeService.updateEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void deleteEquipe_doitAppelerDeleteById() {
        equipeService.deleteEquipe(3L);

        verify(equipeRepository).deleteById(3L);
    }

    @Test
    void getEquipeById_existante() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(nouvelleEquipe(1L, "Alpha")));

        assertThat(equipeService.getEquipeById(1L).getNom()).isEqualTo("Alpha");
    }

    @Test
    void getEquipeById_inexistante_retourneNull() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(equipeService.getEquipeById(99L)).isNull();
    }

    @Test
    void getAllEquipes_doitRetournerLaListe() {
        when(equipeRepository.findAll()).thenReturn(List.of(nouvelleEquipe(1L, "A"), nouvelleEquipe(2L, "B")));

        assertThat(equipeService.getAllEquipes()).hasSize(2);
    }

    @Test
    void getEquipesByEntreprise_doitFiltrerParEntreprise() {
        when(equipeRepository.findByEntrepriseId(7L)).thenReturn(List.of(nouvelleEquipe(1L, "A")));

        List<Equipe> result = equipeService.getEquipesByEntreprise(7L);

        assertThat(result).hasSize(1);
        verify(equipeRepository).findByEntrepriseId(7L);
    }

    @Test
    void assignEquipeToEntreprise_doitLierLEntreprise() {
        Equipe equipe = nouvelleEquipe(1L, "Alpha");
        Entreprise entreprise = new Entreprise();
        entreprise.setId(10L);
        entreprise.setNom("Esprit");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertThat(result.getEntreprise()).isSameAs(entreprise);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignEquipeToProjet_doitAjouterLeProjet() {
        Equipe equipe = nouvelleEquipe(1L, "Alpha");
        Projet projet = new Projet();
        projet.setId(20L);
        projet.setSujet("Migration Cloud");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 20L);

        assertThat(result.getProjets()).containsExactly(projet);
        verify(equipeRepository).save(equipe);
    }
}
