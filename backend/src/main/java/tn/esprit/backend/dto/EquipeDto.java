package tn.esprit.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipeDto {
    private Long id;
    private String nom;
    private String specialite;
    private EntrepriseDto entreprise;
}
