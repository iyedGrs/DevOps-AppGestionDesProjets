package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.dto.EquipeDto;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class EquipeController {

    IEquipeService equipeService;

    @PostMapping("/add")
    public EquipeDto addEquipe(@RequestBody EquipeDto equipeDto) {
        return toDto(equipeService.addEquipe(toEntity(equipeDto)));
    }

    @PutMapping("/update")
    public EquipeDto updateEquipe(@RequestBody EquipeDto equipeDto) {
        return toDto(equipeService.updateEquipe(toEntity(equipeDto)));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeDto getEquipeById(@PathVariable Long id) {
        return toDto(equipeService.getEquipeById(id));
    }

    @GetMapping("/all")
    public List<EquipeDto> getAllEquipes() {
        return equipeService.getAllEquipes().stream().map(this::toDto).toList();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeDto> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId).stream().map(this::toDto).toList();
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeDto assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return toDto(equipeService.assignEquipeToEntreprise(equipeId, entrepriseId));
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeDto assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return toDto(equipeService.assignEquipeToProjet(equipeId, projetId));
    }

    private Equipe toEntity(EquipeDto dto) {
        Entreprise entreprise = null;
        if (dto.getEntreprise() != null) {
            EntrepriseDto entrepriseDto = dto.getEntreprise();
            entreprise = Entreprise.builder()
                    .id(entrepriseDto.getId())
                    .nom(entrepriseDto.getNom())
                    .adresse(entrepriseDto.getAdresse())
                    .build();
        }
        return Equipe.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .specialite(dto.getSpecialite())
                .entreprise(entreprise)
                .build();
    }

    private EquipeDto toDto(Equipe equipe) {
        if (equipe == null) {
            return null;
        }
        EntrepriseDto entrepriseDto = equipe.getEntreprise() == null
                ? null
                : new EntrepriseDto(
                        equipe.getEntreprise().getId(),
                        equipe.getEntreprise().getNom(),
                        equipe.getEntreprise().getAdresse());
        return new EquipeDto(equipe.getId(), equipe.getNom(), equipe.getSpecialite(), entrepriseDto);
    }
}
