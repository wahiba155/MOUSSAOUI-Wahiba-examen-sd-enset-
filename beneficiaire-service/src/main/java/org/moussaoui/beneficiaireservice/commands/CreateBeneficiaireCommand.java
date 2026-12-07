
package org.moussaoui.beneficiaireservice.commands;

import lombok.Value;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

@Value
public class CreateBeneficiaireCommand {

    @TargetAggregateIdentifier
    String id;

    String nom;
    String prenom;
    String rib;
    TypePersonne typePersonne;
}
