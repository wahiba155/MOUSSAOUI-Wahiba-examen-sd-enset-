
package org.moussaoui.virementservice.config;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;

import org.moussaoui.virementservice.commands.*;
import org.moussaoui.virementservice.enums.*;
import org.moussaoui.virementservice.events.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile("test-command")
public class VirementTestConfig {

    @Bean
    CommandLineRunner testVirements(
            CommandGateway gateway,
            EventStore eventStore) {

        return args -> {

            System.out.println("===== TESTS VIREMENTS =====");

            // TEST 1 : montant valide
            String id = UUID.randomUUID().toString();

            envoyer(gateway, creer(id, "1500"));

            var events = eventStore.readEvents(id);

            if (!events.hasNext()
                    || !(events.next().getPayload()
                    instanceof VirementCreatedEvent event)
                    || event.getEtat() != EtatVirement.PENDING
                    || events.hasNext()) {

                throw new IllegalStateException(
                        "Creation ou evenement incorrect");
            }

            System.out.println("CREATION 1500 DH : OK");
            System.out.println("EVENT STORE : OK");

            // TEST 2 : montant <= 100
            testerCreationRefusee(
                    gateway, eventStore,
                    "50", "MONTANT_INVALIDE");

            testerCreationRefusee(
                    gateway, eventStore,
                    "100", "MONTANT_INVALIDE");

            // TEST 3 : montant juste au-dessus de 100
            envoyer(gateway, creer(
                    UUID.randomUUID().toString(), "100.01"));

            System.out.println("MONTANT 100.01 DH : OK");

            // TEST 4 : solde insuffisant
            testerCreationRefusee(
                    gateway, eventStore,
                    "5001", "SOLDE_INSUFFISANT");

            // TEST 5 : montant égal au solde
            envoyer(gateway, creer(
                    UUID.randomUUID().toString(), "5000"));

            System.out.println("MONTANT 5000 DH : OK");

            // TEST 6 : refus PENDING -> PENDING
            testerRefus(gateway,
                    new UpdateEtatVirementCommand(
                            id, EtatVirement.PENDING),
                    "TRANSITION_INTERDITE");

            // TEST 7 : transitions autorisées
            for (EtatVirement etat : new EtatVirement[]{
                    EtatVirement.EXECUTED,
                    EtatVirement.REJECTED,
                    EtatVirement.CANCELED
            }) {

                String virementId =
                        UUID.randomUUID().toString();

                envoyer(gateway, creer(
                        virementId, "1500"));

                envoyer(gateway,
                        new UpdateEtatVirementCommand(
                                virementId, etat));

                var historique =
                        eventStore.readEvents(virementId);

                if (!historique.hasNext()
                        || !(historique.next().getPayload()
                        instanceof VirementCreatedEvent)
                        || !historique.hasNext()
                        || !(historique.next().getPayload()
                        instanceof VirementEtatUpdatedEvent update)
                        || update.getNouvelEtat() != etat
                        || update.getAncienEtat()
                        != EtatVirement.PENDING
                        || historique.hasNext()) {

                    throw new IllegalStateException(
                            "Historique incorrect");
                }

                System.out.println(
                        "PENDING -> " + etat + " : OK");

                // Une nouvelle transition doit être refusée
                EtatVirement cible =
                        etat == EtatVirement.EXECUTED
                                ? EtatVirement.CANCELED
                                : EtatVirement.EXECUTED;

                testerRefus(gateway,
                        new UpdateEtatVirementCommand(
                                virementId, cible),
                        "TRANSITION_INTERDITE");

                if (compterEvents(eventStore, virementId) != 2) {

                    throw new IllegalStateException(
                            "Evenement invalide enregistre");
                }

                System.out.println(
                        etat + " -> " + cible
                                + " : REFUS OK");
            }

            System.out.println(
                    "===== TOUS LES TESTS VIREMENTS OK =====");
        };
    }

    private CreateVirementCommand creer(
            String id, String montant) {

        return new CreateVirementCommand(
                id,
                "BENEFICIAIRE-TEST",
                "123456789012345678901234",
                new BigDecimal(montant),
                "Test virement",
                LocalDateTime.now(),
                TypeVirement.NORMAL
        );
    }

    private void envoyer(
            CommandGateway gateway,
            Object command) throws Exception {

        gateway.send(command)
                .get(15, TimeUnit.SECONDS);
    }

    private void testerRefus(
            CommandGateway gateway,
            Object command,
            String erreurAttendue) throws Exception {

        try {

            envoyer(gateway, command);

            throw new IllegalStateException(
                    "Commande invalide acceptee");

        } catch (ExecutionException e) {

            Throwable cause = e;
            boolean trouve = false;

            while (cause != null) {

                if (cause.getMessage() != null
                        && cause.getMessage()
                        .contains(erreurAttendue)) {

                    trouve = true;
                    break;
                }

                cause = cause.getCause();
            }

            if (!trouve) {
                throw e;
            }
        }
    }

    private void testerCreationRefusee(
            CommandGateway gateway,
            EventStore eventStore,
            String montant,
            String erreur) throws Exception {

        String id = UUID.randomUUID().toString();

        testerRefus(gateway, creer(id, montant), erreur);

        if (eventStore.readEvents(id).hasNext()) {

            throw new IllegalStateException(
                    "Evenement invalide enregistre");
        }

        System.out.println(
                "MONTANT " + montant
                        + " DH : " + erreur + " - REFUS OK");
    }

    private int compterEvents(
            EventStore eventStore, String id) {

        var events = eventStore.readEvents(id);

        int count = 0;

        while (events.hasNext()) {
            events.next();
            count++;
        }

        return count;
    }
}
