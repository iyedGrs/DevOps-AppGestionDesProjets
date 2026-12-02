package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetDetailleServiceImplTest {
    private ProjetDetailleRepository projetDetailleRepository;
    private ProjetRepository projetRepository;
    private ProjetDetailleServiceImpl service;

    @BeforeEach
    void setUp() {
        projetDetailleRepository = mock(ProjetDetailleRepository.class);
        projetRepository = mock(ProjetRepository.class);
        service = new ProjetDetailleServiceImpl(projetDetailleRepository, projetRepository);
    }

    @Test
    void delegatesProjetDetailleOperationsAndAssignmentToRepositories() {
        ProjetDetaille projetDetaille = new ProjetDetaille();
        projetDetaille.setId(1L);
        Projet projet = new Projet();
        projet.setId(2L);

        when(projetDetailleRepository.save(any(ProjetDetaille.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(projetDetaille));
        when(projetDetailleRepository.findByProjetId(2L)).thenReturn(List.of(projetDetaille));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));

        assertSame(projetDetaille, service.addProjetDetaille(projetDetaille));
        assertSame(projetDetaille, service.updateProjetDetaille(projetDetaille));
        assertSame(projetDetaille, service.getProjetDetailleById(1L));
        assertSame(projetDetaille, service.getAllProjetsDetailles().get(0));
        assertSame(projetDetaille, service.getProjetDetaillesByProjet(2L).get(0));
        assertNull(service.getProjetDetailleById(404L));

        assertSame(projetDetaille, service.assignProjetDetailleToProjet(1L, 2L));
        assertSame(projet, projetDetaille.getProjet());

        service.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
        verify(projetDetailleRepository, org.mockito.Mockito.times(3)).save(projetDetaille);
    }
}
