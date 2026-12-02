package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EquipeServiceImplTest {
    private EquipeRepository equipeRepository;
    private EntrepriseRepository entrepriseRepository;
    private ProjetRepository projetRepository;
    private EquipeServiceImpl service;

    @BeforeEach
    void setUp() {
        equipeRepository = mock(EquipeRepository.class);
        entrepriseRepository = mock(EntrepriseRepository.class);
        projetRepository = mock(ProjetRepository.class);
        service = new EquipeServiceImpl(equipeRepository, entrepriseRepository, projetRepository);
    }

    @Test
    void delegatesEquipeOperationsAndAssignmentsToRepositories() {
        Equipe equipe = new Equipe();
        equipe.setId(1L);
        Entreprise entreprise = new Entreprise();
        entreprise.setId(2L);
        Projet projet = new Projet();
        projet.setId(3L);

        when(equipeRepository.save(any(Equipe.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));
        when(equipeRepository.findByEntrepriseId(2L)).thenReturn(List.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));

        assertSame(equipe, service.addEquipe(equipe));
        assertSame(equipe, service.updateEquipe(equipe));
        assertSame(equipe, service.getEquipeById(1L));
        assertSame(equipe, service.getAllEquipes().get(0));
        assertSame(equipe, service.getEquipesByEntreprise(2L).get(0));
        assertNull(service.getEquipeById(404L));

        assertSame(equipe, service.assignEquipeToEntreprise(1L, 2L));
        assertSame(entreprise, equipe.getEntreprise());
        assertSame(equipe, service.assignEquipeToProjet(1L, 3L));
        assertEquals(List.of(projet), equipe.getProjets());

        service.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
        verify(equipeRepository, org.mockito.Mockito.times(4)).save(equipe);
    }
}
