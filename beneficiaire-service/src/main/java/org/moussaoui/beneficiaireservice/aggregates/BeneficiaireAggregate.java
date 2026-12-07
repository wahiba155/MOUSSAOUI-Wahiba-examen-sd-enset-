
package org.moussaoui.beneficiaireservice.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import org.moussaoui.beneficiaireservice.commands.CreateBeneficiaireCommand;
import org.moussaoui.beneficiaireservice.events.BeneficiaireCreatedEvent;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaireAggregate {

    @AggregateIdentifier
    private String id;

    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;

    // Constructeur vide obligatoire pour Axon
    public BeneficiaireAggregate() {
    }

    @CommandHandler
    public BeneficiaireAggregate(
            CreateBeneficiaireCommand command
    ) {

        // Vérification du nom
        if (command.getNom() == null
                || command.getNom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire"
            );
        }

        // Vérification du prénom
        if (command.getPrenom() == null
                || command.getPrenom().isBlank()) {
            throw new IllegalArgumentException(
                    "Le prenom est obligatoire"
            );
        }

        // Vérification du type de personne
        if (command.getTypePersonne() == null) {
            throw new IllegalArgumentException(
                    "Le type de personne est obligatoire"
            );
        }

        // Vérification du RIB
        if (!verifierRib(command.getRib())) {
            throw new IllegalArgumentException(
                    "RIB_INVALIDE"
            );
        }

        // Publication de l'événement
        apply(new BeneficiaireCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getTypePersonne()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaireCreatedEvent event) {

        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    // Simulation du service REST de validation du RIB
    private boolean verifierRib(String rib) {

        return rib != null
                && rib.matches("[0-9]{24}");
    }
}
