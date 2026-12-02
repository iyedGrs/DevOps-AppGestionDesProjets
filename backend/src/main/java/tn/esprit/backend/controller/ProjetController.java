package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDto;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class ProjetController {

    IProjetService projetService;

    @PostMapping("/add")
    public ProjetDto addProjet(@RequestBody ProjetDto projetDto) {
        return toDto(projetService.addProjet(toEntity(projetDto)));
    }

    @PutMapping("/update")
    public ProjetDto updateProjet(@RequestBody ProjetDto projetDto) {
        return toDto(projetService.updateProjet(toEntity(projetDto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDto getProjetById(@PathVariable Long id) {
        return toDto(projetService.getProjetById(id));
    }

    @GetMapping("/all")
    public List<ProjetDto> getAllProjets() {
        return projetService.getAllProjets().stream().map(this::toDto).toList();
    }

    private Projet toEntity(ProjetDto dto) {
        return Projet.builder()
                .id(dto.getId())
                .sujet(dto.getSujet())
                .build();
    }

    private ProjetDto toDto(Projet projet) {
        if (projet == null) {
            return null;
        }
        return new ProjetDto(projet.getId(), projet.getSujet());
    }
}
