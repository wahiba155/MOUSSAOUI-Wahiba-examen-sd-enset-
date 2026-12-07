
package org.moussaoui.virementservice.aggregates;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import org.moussaoui.virementservice.commands.*;
import org.moussaoui.virementservice.events.*;
import org.moussaoui.virementservice.enums.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class VirementAggregate {

    @AggregateIdentifier
    private String id;

    private String beneficiaireId;
    private String ribSource;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    private TypeVirement type;
    private EtatVirement etat;

    public VirementAggregate() {
    }

    // =====================================
    // COMMAND : CREATION DU VIREMENT
    // =====================================

    @CommandHandler
    public VirementAggregate(CreateVirementCommand command) {

        if (command.getBeneficiaireId() == null
                || command.getBeneficiaireId().isBlank()
                || command.getBeneficiaireId().length() > 255) {

            throw new IllegalArgumentException(
                    "BENEFICIAIRE_INVALIDE");
        }

        if (command.getRibSource() == null
                || !command.getRibSource().matches("[0-9]{24}")) {

            throw new IllegalArgumentException(
                    "RIB_SOURCE_INVALIDE");
        }

        if (command.getMontant() == null
                || command.getMontant().compareTo(
                new BigDecimal("100")) <= 0) {

            throw new IllegalArgumentException(
                    "MONTANT_INVALIDE");
        }

        if (command.getMontant()
                .stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "MONTANT_INVALIDE");
        }

        if (!verifierSolde(
                command.getRibSource(),
                command.getMontant())) {

            throw new IllegalArgumentException(
                    "SOLDE_INSUFFISANT");
        }

        if (command.getType() == null
                || command.getDate() == null) {

            throw new IllegalArgumentException(
                    "DONNEES_INVALIDES");
        }

        if (command.getDescription() != null
                && command.getDescription().length() > 255) {

            throw new IllegalArgumentException(
                    "DESCRIPTION_INVALIDE");
        }

        apply(new VirementCreatedEvent(
                command.getId(),
                command.getBeneficiaireId(),
                command.getRibSource(),
                command.getMontant(),
                command.getDescription(),
                command.getDate(),
                command.getType(),
                EtatVirement.PENDING
        ));
    }

    // =====================================
    // COMMAND : CHANGEMENT D'ETAT
    // =====================================

    @CommandHandler
    public void handle(UpdateEtatVirementCommand command) {

        if (this.etat != EtatVirement.PENDING) {

            throw new IllegalArgumentException(
                    "TRANSITION_INTERDITE");
        }

        if (command.getNouvelEtat() == null
                || command.getNouvelEtat() == EtatVirement.PENDING) {

            throw new IllegalArgumentException(
                    "TRANSITION_INTERDITE");
        }

        apply(new VirementEtatUpdatedEvent(
                this.id,
                this.etat,
                command.getNouvelEtat()
        ));
    }

    // =====================================
    // EVENT SOURCING : CREATION
    // =====================================

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {

        this.id = event.getId();
        this.beneficiaireId = event.getBeneficiaireId();
        this.ribSource = event.getRibSource();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.etat = event.getEtat();
    }

    // =====================================
    // EVENT SOURCING : CHANGEMENT D'ETAT
    // =====================================

    @EventSourcingHandler
    public void on(VirementEtatUpdatedEvent event) {

        this.etat = event.getNouvelEtat();
    }

    // =====================================
    // SIMULATION DU SERVICE BANCAIRE
    // =====================================

    private boolean verifierSolde(
            String ribSource, BigDecimal montant) {

        BigDecimal soldeDisponible =
                new BigDecimal("5000.00");

        return montant.compareTo(soldeDisponible) <= 0;
    }
}
