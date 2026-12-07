package org.moussaoui.virementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.moussaoui.virementservice.enums.TypeVirement;

import java.math.BigDecimal;

@Data
public class CreateVirementRequest {

    @NotBlank
    private String beneficiaireId;

    @NotBlank
    private String ribSource;

    @NotNull
    private BigDecimal montant;

    @Size(max = 255)
    private String description;

    @NotNull
    private TypeVirement type;
}