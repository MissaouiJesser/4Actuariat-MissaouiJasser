package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IEquipeService equipeService;

    private Equipe equipe(Long id, String nom) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite("DevOps");
        return e;
    }

    @Test
    void addEquipe_retourneLEquipeCreee() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alpha\",\"specialite\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Alpha"));
    }

    @Test
    void updateEquipe_retourneLEquipeModifiee() throws Exception {
        when(equipeService.updateEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Beta"));

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Beta\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Beta"));
    }

    @Test
    void deleteEquipe_appelleLeService() throws Exception {
        mockMvc.perform(delete("/equipe/delete/3"))
                .andExpect(status().isOk());

        verify(equipeService).deleteEquipe(3L);
    }

    @Test
    void getEquipeById_retourneLEquipe() throws Exception {
        when(equipeService.getEquipeById(1L)).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specialite").value("DevOps"));
    }

    @Test
    void getAllEquipes_retourneLaListe() throws Exception {
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe(1L, "A"), equipe(2L, "B")));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getEquipesByEntreprise_retourneLesEquipesDeLEntreprise() throws Exception {
        when(equipeService.getEquipesByEntreprise(5L)).thenReturn(List.of(equipe(1L, "Alpha")));

        mockMvc.perform(get("/equipe/by-entreprise/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Alpha"));
    }

    @Test
    void assignEquipeToEntreprise_retourneLEquipeLiee() throws Exception {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(5L);
        entreprise.setNom("Esprit");
        Equipe equipe = equipe(1L, "Alpha");
        equipe.setEntreprise(entreprise);
        when(equipeService.assignEquipeToEntreprise(1L, 5L)).thenReturn(equipe);

        mockMvc.perform(put("/equipe/assign-entreprise/1/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise.nom").value("Esprit"));
    }

    @Test
    void assignEquipeToProjet_appelleLeService() throws Exception {
        when(equipeService.assignEquipeToProjet(1L, 9L)).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(put("/equipe/assign-projet/1/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alpha"));

        verify(equipeService).assignEquipeToProjet(1L, 9L);
    }
}
