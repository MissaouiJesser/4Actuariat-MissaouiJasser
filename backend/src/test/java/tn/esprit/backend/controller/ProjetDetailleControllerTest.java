package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetDetailleService projetDetailleService;

    private ProjetDetaille detail(Long id, String technologie) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setDescription("Module " + technologie);
        d.setTechnologie(technologie);
        d.setCoutProvisoire(12000.0);
        return d;
    }

    @Test
    void addProjetDetaille_retourneLeDetailCree() throws Exception {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class))).thenReturn(detail(1L, "Spring"));

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Module Spring\",\"technologie\":\"Spring\",\"coutProvisoire\":12000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Spring"))
                .andExpect(jsonPath("$.coutProvisoire").value(12000.0));
    }

    @Test
    void updateProjetDetaille_retourneLeDetailModifie() throws Exception {
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class))).thenReturn(detail(1L, "Angular"));

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"technologie\":\"Angular\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Angular"));
    }

    @Test
    void deleteProjetDetaille_appelleLeService() throws Exception {
        mockMvc.perform(delete("/projet-detaille/delete/4"))
                .andExpect(status().isOk());

        verify(projetDetailleService).deleteProjetDetaille(4L);
    }

    @Test
    void getProjetDetailleById_retourneLeDetail() throws Exception {
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(detail(1L, "Docker"));

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Docker"));
    }

    @Test
    void getAllProjetsDetailles_retourneLaListe() throws Exception {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(detail(1L, "A"), detail(2L, "B")));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getProjetDetaillesByProjet_retourneLesDetailsDuProjet() throws Exception {
        when(projetDetailleService.getProjetDetaillesByProjet(8L)).thenReturn(List.of(detail(1L, "Kubernetes")));

        mockMvc.perform(get("/projet-detaille/by-projet/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].technologie").value("Kubernetes"));
    }

    @Test
    void assignProjetDetailleToProjet_appelleLeService() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 8L)).thenReturn(detail(1L, "Jenkins"));

        mockMvc.perform(put("/projet-detaille/assign-projet/1/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Jenkins"));

        verify(projetDetailleService).assignProjetDetailleToProjet(1L, 8L);
    }
}
