package org.moussaoui.virementservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.moussaoui.virementservice.enums.EtatVirement;

public class UpdateEtatVirementCommand {

    @TargetAggregateIdentifier
    private final String id;

    private final EtatVirement nouvelEtat;

    public UpdateEtatVirementCommand(
            String id, EtatVirement nouvelEtat) {

        this.id = id;
        this.nouvelEtat = nouvelEtat;
    }

    public String getId() {
        return id;
    }

    public EtatVirement getNouvelEtat() {
        return nouvelEtat;
    }
}