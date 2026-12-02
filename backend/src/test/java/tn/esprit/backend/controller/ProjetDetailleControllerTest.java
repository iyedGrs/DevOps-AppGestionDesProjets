package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetDetailleControllerTest {
    private IProjetDetailleService projetDetailleService;
    private ProjetDetailleController controller;

    @BeforeEach
    void setUp() {
        projetDetailleService = mock(IProjetDetailleService.class);
        controller = new ProjetDetailleController(projetDetailleService);
    }

    @Test
    void addAndUpdateMapDtosToEntitiesAndBack() {
        LocalDate dateDebut = LocalDate.of(2026, 1, 15);
        ProjetDetaille savedProjetDetaille = ProjetDetaille.builder()
                .id(7L)
                .description("API")
                .technologie("Java")
                .coutProvisoire(1200.0)
                .dateDebut(dateDebut)
                .build();
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class))).thenReturn(savedProjetDetaille);
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class))).thenReturn(savedProjetDetaille);

        ProjetDetailleDto input = new ProjetDetailleDto(null, "API", "Java", 1200.0, dateDebut);
        ProjetDetailleDto expected = new ProjetDetailleDto(7L, "API", "Java", 1200.0, dateDebut);
        assertProjetDetaille(controller.addProjetDetaille(input), expected);
        assertProjetDetaille(controller.updateProjetDetaille(new ProjetDetailleDto(
                7L, "API", "Java", 1200.0, dateDebut)), expected);
        verify(projetDetailleService).addProjetDetaille(argThat(projet ->
                projet.getId() == null
                        && "API".equals(projet.getDescription())
                        && "Java".equals(projet.getTechnologie())
                        && projet.getCoutProvisoire().equals(1200.0)
                        && dateDebut.equals(projet.getDateDebut())));
    }

    @Test
    void readsAssignsAndDeletesProjetDetailles() {
        ProjetDetaille projetDetaille = ProjetDetaille.builder()
                .id(7L)
                .description("API")
                .technologie("Java")
                .coutProvisoire(1200.0)
                .dateDebut(LocalDate.of(2026, 1, 15))
                .build();
        when(projetDetailleService.getProjetDetailleById(7L)).thenReturn(projetDetaille);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(projetDetaille));
        when(projetDetailleService.getProjetDetaillesByProjet(4L)).thenReturn(List.of(projetDetaille));
        when(projetDetailleService.assignProjetDetailleToProjet(7L, 4L)).thenReturn(projetDetaille);

        ProjetDetailleDto expected = new ProjetDetailleDto(
                7L, "API", "Java", 1200.0, LocalDate.of(2026, 1, 15));
        assertProjetDetaille(controller.getProjetDetailleById(7L), expected);
        List<ProjetDetailleDto> projetsDetailles = controller.getAllProjetsDetailles();
        assertEquals(1, projetsDetailles.size());
        assertProjetDetaille(projetsDetailles.get(0), expected);
        List<ProjetDetailleDto> byProjet = controller.getProjetDetaillesByProjet(4L);
        assertEquals(1, byProjet.size());
        assertProjetDetaille(byProjet.get(0), expected);
        assertProjetDetaille(controller.assignProjetDetailleToProjet(7L, 4L), expected);
        assertNull(controller.getProjetDetailleById(404L));

        controller.deleteProjetDetaille(7L);
        verify(projetDetailleService).deleteProjetDetaille(7L);
    }

    private void assertProjetDetaille(ProjetDetailleDto actual, ProjetDetailleDto expected) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getDescription(), actual.getDescription());
        assertEquals(expected.getTechnologie(), actual.getTechnologie());
        assertEquals(expected.getCoutProvisoire(), actual.getCoutProvisoire());
        assertEquals(expected.getDateDebut(), actual.getDateDebut());
    }
}
