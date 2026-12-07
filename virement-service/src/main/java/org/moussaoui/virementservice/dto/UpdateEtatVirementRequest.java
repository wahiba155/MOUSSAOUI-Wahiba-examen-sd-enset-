package org.moussaoui.virementservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.moussaoui.virementservice.enums.EtatVirement;

@Data
public class UpdateEtatVirementRequest {

    @NotNull
    private EtatVirement nouvelEtat;
}