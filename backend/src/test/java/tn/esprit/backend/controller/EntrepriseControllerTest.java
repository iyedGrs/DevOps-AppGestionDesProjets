package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntrepriseControllerTest {
    private IEntrepriseService entrepriseService;
    private EntrepriseController controller;

    @BeforeEach
    void setUp() {
        entrepriseService = mock(IEntrepriseService.class);
        controller = new EntrepriseController(entrepriseService);
    }

    @Test
    void addAndUpdateMapDtosToEntitiesAndBack() {
        Entreprise savedEntreprise = Entreprise.builder()
                .id(1L)
                .nom("Acme")
                .adresse("Tunis")
                .build();
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenReturn(savedEntreprise);
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenReturn(savedEntreprise);

        EntrepriseDto added = controller.addEntreprise(new EntrepriseDto(null, "Acme", "Tunis"));
        EntrepriseDto updated = controller.updateEntreprise(new EntrepriseDto(1L, "Acme", "Tunis"));

        assertEntreprise(added, 1L, "Acme", "Tunis");
        assertEntreprise(updated, 1L, "Acme", "Tunis");
        verify(entrepriseService).addEntreprise(argThat(entreprise ->
                entreprise.getId() == null
                        && "Acme".equals(entreprise.getNom())
                        && "Tunis".equals(entreprise.getAdresse())));
        verify(entrepriseService).updateEntreprise(argThat(entreprise ->
                entreprise.getId().equals(1L)
                        && "Acme".equals(entreprise.getNom())
                        && "Tunis".equals(entreprise.getAdresse())));
    }

    @Test
    void readsAndDeletesEnterprises() {
        Entreprise entreprise = Entreprise.builder()
                .id(1L)
                .nom("Acme")
                .adresse("Tunis")
                .build();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entreprise));

        assertEntreprise(controller.getEntrepriseById(1L), 1L, "Acme", "Tunis");
        List<EntrepriseDto> entreprises = controller.getAllEntreprises();
        assertEquals(1, entreprises.size());
        assertEntreprise(entreprises.get(0), 1L, "Acme", "Tunis");
        assertNull(controller.getEntrepriseById(404L));

        controller.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    private void assertEntreprise(EntrepriseDto actual, Long id, String nom, String adresse) {
        assertEquals(id, actual.getId());
        assertEquals(nom, actual.getNom());
        assertEquals(adresse, actual.getAdresse());
    }
}
