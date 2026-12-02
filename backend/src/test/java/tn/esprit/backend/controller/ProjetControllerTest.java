package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetControllerTest {
    private IProjetService projetService;
    private ProjetController controller;

    @BeforeEach
    void setUp() {
        projetService = mock(IProjetService.class);
        controller = new ProjetController(projetService);
    }

    @Test
    void addAndUpdateMapDtosToEntitiesAndBack() {
        Projet savedProjet = Projet.builder().id(4L).sujet("Migration").build();
        when(projetService.addProjet(any(Projet.class))).thenReturn(savedProjet);
        when(projetService.updateProjet(any(Projet.class))).thenReturn(savedProjet);

        assertProjet(controller.addProjet(new ProjetDto(null, "Migration")), 4L, "Migration");
        assertProjet(controller.updateProjet(new ProjetDto(4L, "Migration")), 4L, "Migration");
        verify(projetService).addProjet(argThat(projet ->
                projet.getId() == null && "Migration".equals(projet.getSujet())));
        verify(projetService).updateProjet(argThat(projet ->
                projet.getId().equals(4L) && "Migration".equals(projet.getSujet())));
    }

    @Test
    void readsAndDeletesProjets() {
        Projet projet = Projet.builder().id(4L).sujet("Migration").build();
        when(projetService.getProjetById(4L)).thenReturn(projet);
        when(projetService.getAllProjets()).thenReturn(List.of(projet));

        assertProjet(controller.getProjetById(4L), 4L, "Migration");
        List<ProjetDto> projets = controller.getAllProjets();
        assertEquals(1, projets.size());
        assertProjet(projets.get(0), 4L, "Migration");
        assertNull(controller.getProjetById(404L));

        controller.deleteProjet(4L);
        verify(projetService).deleteProjet(4L);
    }

    private void assertProjet(ProjetDto actual, Long id, String sujet) {
        assertEquals(id, actual.getId());
        assertEquals(sujet, actual.getSujet());
    }
}
