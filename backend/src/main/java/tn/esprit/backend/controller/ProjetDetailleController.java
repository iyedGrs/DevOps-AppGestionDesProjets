package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.ProjetDetailleDto;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class ProjetDetailleController {

    IProjetDetailleService projetDetailleService;

    @PostMapping("/add")
    public ProjetDetailleDto addProjetDetaille(@RequestBody ProjetDetailleDto projetDetailleDto) {
        return toDto(projetDetailleService.addProjetDetaille(toEntity(projetDetailleDto)));
    }

    @PutMapping("/update")
    public ProjetDetailleDto updateProjetDetaille(@RequestBody ProjetDetailleDto projetDetailleDto) {
        return toDto(projetDetailleService.updateProjetDetaille(toEntity(projetDetailleDto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleDto getProjetDetailleById(@PathVariable Long id) {
        return toDto(projetDetailleService.getProjetDetailleById(id));
    }

    @GetMapping("/all")
    public List<ProjetDetailleDto> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles().stream().map(this::toDto).toList();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleDto> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId).stream().map(this::toDto).toList();
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleDto assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return toDto(projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId));
    }

    private ProjetDetaille toEntity(ProjetDetailleDto dto) {
        return ProjetDetaille.builder()
                .id(dto.getId())
                .description(dto.getDescription())
                .technologie(dto.getTechnologie())
                .coutProvisoire(dto.getCoutProvisoire())
                .dateDebut(dto.getDateDebut())
                .build();
    }

    private ProjetDetailleDto toDto(ProjetDetaille projetDetaille) {
        if (projetDetaille == null) {
            return null;
        }
        return new ProjetDetailleDto(
                projetDetaille.getId(),
                projetDetaille.getDescription(),
                projetDetaille.getTechnologie(),
                projetDetaille.getCoutProvisoire(),
                projetDetaille.getDateDebut());
    }
}
