package org.moussaoui.virementservice.events;

import lombok.Value;
import org.moussaoui.virementservice.enums.EtatVirement;
import org.moussaoui.virementservice.enums.TypeVirement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
public class VirementCreatedEvent {

    String id;
    String beneficiaireId;
    String ribSource;
    BigDecimal montant;
    String description;
    LocalDateTime date;
    TypeVirement type;
    EtatVirement etat;
}