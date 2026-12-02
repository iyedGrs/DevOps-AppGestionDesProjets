package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjetServiceImplTest {
    private ProjetRepository projetRepository;
    private ProjetServiceImpl service;

    @BeforeEach
    void setUp() {
        projetRepository = mock(ProjetRepository.class);
        service = new ProjetServiceImpl(projetRepository);
    }

    @Test
    void delegatesProjetOperationsToRepository() {
        Projet projet = new Projet();
        projet.setId(1L);
        when(projetRepository.save(any(Projet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(projetRepository.findAll()).thenReturn(List.of(projet));

        assertSame(projet, service.addProjet(projet));
        assertSame(projet, service.updateProjet(projet));
        assertSame(projet, service.getProjetById(1L));
        assertSame(projet, service.getAllProjets().get(0));
        assertNull(service.getProjetById(404L));

        service.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
        verify(projetRepository, org.mockito.Mockito.times(2)).save(projet);
    }
}
