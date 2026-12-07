package org.moussaoui.virementservice.events;

import lombok.Value;
import org.moussaoui.virementservice.enums.EtatVirement;

@Value
public class VirementEtatUpdatedEvent {

    String id;
    EtatVirement ancienEtat;
    EtatVirement nouvelEtat;
}