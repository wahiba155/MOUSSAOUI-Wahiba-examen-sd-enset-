
package org.moussaoui.beneficiaireservice.events;

import lombok.Value;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

@Value
public class BeneficiaireCreatedEvent {

    String id;
    String nom;
    String prenom;
    String rib;
    TypePersonne typePersonne;
}
