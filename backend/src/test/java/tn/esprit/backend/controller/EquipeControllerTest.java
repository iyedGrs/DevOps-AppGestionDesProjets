package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EquipeControllerTest {
    private IEquipeService equipeService;
    private EquipeController controller;

    @BeforeEach
    void setUp() {
        equipeService = mock(IEquipeService.class);
        controller = new EquipeController(equipeService);
    }

    @Test
    void addAndUpdateMapEquipeDtosIncludingEntreprise() {
        Entreprise entreprise = Entreprise.builder()
                .id(5L)
                .nom("Acme")
                .adresse("Tunis")
                .build();
        Equipe savedEquipe = Equipe.builder()
                .id(2L)
                .nom("Platform")
                .specialite("Cloud")
                .entreprise(entreprise)
                .build();
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(savedEquipe);
        when(equipeService.updateEquipe(any(Equipe.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EquipeDto added = controller.addEquipe(new EquipeDto(
                null, "Platform", "Cloud", new EntrepriseDto(5L, "Acme", "Tunis")));
        EquipeDto updated = controller.updateEquipe(new EquipeDto(2L, "Platform", "Cloud", null));

        assertEquipe(added, 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        assertEquipe(updated, 2L, "Platform", "Cloud", null, null, null);
        verify(equipeService).addEquipe(argThat(equipe ->
                equipe.getId() == null
                        && equipe.getEntreprise() != null
                        && equipe.getEntreprise().getId().equals(5L)
                        && "Acme".equals(equipe.getEntreprise().getNom())));
        verify(equipeService).updateEquipe(argThat(equipe ->
                equipe.getId().equals(2L) && equipe.getEntreprise() == null));
    }

    @Test
    void readsAssignsAndDeletesEquipes() {
        Entreprise entreprise = Entreprise.builder().id(5L).nom("Acme").adresse("Tunis").build();
        Equipe equipe = Equipe.builder()
                .id(2L)
                .nom("Platform")
                .specialite("Cloud")
                .entreprise(entreprise)
                .build();
        Equipe unassignedEquipe = Equipe.builder().id(3L).nom("QA").specialite("Testing").build();
        when(equipeService.getEquipeById(2L)).thenReturn(equipe);
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe, unassignedEquipe));
        when(equipeService.getEquipesByEntreprise(5L)).thenReturn(List.of(equipe));
        when(equipeService.assignEquipeToEntreprise(2L, 5L)).thenReturn(equipe);
        when(equipeService.assignEquipeToProjet(2L, 8L)).thenReturn(equipe);

        assertEquipe(controller.getEquipeById(2L), 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        List<EquipeDto> equipes = controller.getAllEquipes();
        assertEquals(2, equipes.size());
        assertEquipe(equipes.get(0), 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        assertEquipe(equipes.get(1), 3L, "QA", "Testing", null, null, null);
        List<EquipeDto> equipesByEntreprise = controller.getEquipesByEntreprise(5L);
        assertEquals(1, equipesByEntreprise.size());
        assertEquipe(equipesByEntreprise.get(0), 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        assertEquipe(controller.assignEquipeToEntreprise(2L, 5L), 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        assertEquipe(controller.assignEquipeToProjet(2L, 8L), 2L, "Platform", "Cloud", 5L, "Acme", "Tunis");
        assertNull(controller.getEquipeById(404L));

        controller.deleteEquipe(2L);
        verify(equipeService).deleteEquipe(2L);
    }

    private void assertEquipe(
            EquipeDto actual,
            Long id,
            String nom,
            String specialite,
            Long entrepriseId,
            String entrepriseNom,
            String entrepriseAdresse) {
        assertEquals(id, actual.getId());
        assertEquals(nom, actual.getNom());
        assertEquals(specialite, actual.getSpecialite());
        if (entrepriseId == null) {
            assertNull(actual.getEntreprise());
            return;
        }
        EntrepriseDto entreprise = actual.getEntreprise();
        assertEquals(entrepriseId, entreprise.getId());
        assertEquals(entrepriseNom, entreprise.getNom());
        assertEquals(entrepriseAdresse, entreprise.getAdresse());
    }
}
