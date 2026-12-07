package org.moussaoui.virementservice.commands;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.moussaoui.virementservice.enums.TypeVirement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
public class CreateVirementCommand {

    @TargetAggregateIdentifier
    String id;

    String beneficiaireId;
    String ribSource;
    BigDecimal montant;
    String description;
    LocalDateTime date;
    TypeVirement type;
}