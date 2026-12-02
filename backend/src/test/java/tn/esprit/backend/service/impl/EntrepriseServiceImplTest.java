package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntrepriseServiceImplTest {
    private EntrepriseRepository entrepriseRepository;
    private EntrepriseServiceImpl service;

    @BeforeEach
    void setUp() {
        entrepriseRepository = mock(EntrepriseRepository.class);
        service = new EntrepriseServiceImpl(entrepriseRepository);
    }

    @Test
    void delegatesEntrepriseOperationsToRepository() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);
        when(entrepriseRepository.save(any(Entreprise.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));

        assertSame(entreprise, service.addEntreprise(entreprise));
        assertSame(entreprise, service.updateEntreprise(entreprise));
        assertSame(entreprise, service.getEntrepriseById(1L));
        assertSame(entreprise, service.getAllEntreprises().get(0));
        assertNull(service.getEntrepriseById(404L));

        service.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
        verify(entrepriseRepository, org.mockito.Mockito.times(2)).save(entreprise);
    }
}
