package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetService projetService;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    void addProjet_retourneLeProjetCree() throws Exception {
        when(projetService.addProjet(any(Projet.class))).thenReturn(projet(1L, "ERP"));

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"ERP\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("ERP"));
    }

    @Test
    void updateProjet_retourneLeProjetModifie() throws Exception {
        when(projetService.updateProjet(any(Projet.class))).thenReturn(projet(1L, "ERP v2"));

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"ERP v2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("ERP v2"));
    }

    @Test
    void deleteProjet_appelleLeService() throws Exception {
        mockMvc.perform(delete("/projet/delete/2"))
                .andExpect(status().isOk());

        verify(projetService).deleteProjet(2L);
    }

    @Test
    void getProjetById_retourneLeProjet() throws Exception {
        when(projetService.getProjetById(1L)).thenReturn(projet(1L, "ERP"));

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("ERP"));
    }

    @Test
    void getAllProjets_retourneLaListe() throws Exception {
        when(projetService.getAllProjets()).thenReturn(List.of(projet(1L, "A"), projet(2L, "B"), projet(3L, "C")));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }
}
