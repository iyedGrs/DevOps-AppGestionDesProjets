package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.dto.EntrepriseDto;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin}")
public class EntrepriseController {

   IEntrepriseService entrepriseService;

   @PostMapping("/add")
   public EntrepriseDto addEntreprise(@RequestBody EntrepriseDto entrepriseDto) {
      return toDto(entrepriseService.addEntreprise(toEntity(entrepriseDto)));
   }

   @PutMapping("/update")
   public EntrepriseDto updateEntreprise(@RequestBody EntrepriseDto entrepriseDto) {
      return toDto(entrepriseService.updateEntreprise(toEntity(entrepriseDto)));
   }

   @DeleteMapping("/delete/{id}")
   public void deleteEntreprise(@PathVariable Long id) {
      entrepriseService.deleteEntreprise(id);
   }

   @GetMapping("/get/{id}")
   public EntrepriseDto getEntrepriseById(@PathVariable Long id) {
      return toDto(entrepriseService.getEntrepriseById(id));
   }

   @GetMapping("/all")
   public List<EntrepriseDto> getAllEntreprises() {
      return entrepriseService.getAllEntreprises().stream().map(this::toDto).toList();
   }

   private Entreprise toEntity(EntrepriseDto dto) {
      return Entreprise.builder()
              .id(dto.getId())
              .nom(dto.getNom())
              .adresse(dto.getAdresse())
              .build();
   }

   private EntrepriseDto toDto(Entreprise entreprise) {
      if (entreprise == null) {
         return null;
      }
      return new EntrepriseDto(entreprise.getId(), entreprise.getNom(), entreprise.getAdresse());
   }
}
