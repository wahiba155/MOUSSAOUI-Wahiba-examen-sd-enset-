package org.moussaoui.beneficiaireservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

@Data
public class CreateBeneficiaireRequest {

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @NotBlank
    private String rib;

    @NotNull
    private TypePersonne typePersonne;
}