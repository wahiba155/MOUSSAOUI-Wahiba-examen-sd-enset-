
package org.moussaoui.beneficiaireservice.config;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;

import org.moussaoui.beneficiaireservice.commands.CreateBeneficiaireCommand;
import org.moussaoui.beneficiaireservice.events.BeneficiaireCreatedEvent;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile("test-command")
public class BeneficiaireCommandTestConfig {

    @Bean
    CommandLineRunner testCommands(
            CommandGateway commandGateway,
            EventStore eventStore
    ) {

        return args -> {

            System.out.println(
                    "===== TEST 1 : RIB VALIDE ====="
            );

            String id = UUID.randomUUID().toString();

            CreateBeneficiaireCommand command =
                    new CreateBeneficiaireCommand(
                            id,
                            "Alami",
                            "Ahmed",
                            "123456789012345678901234",
                            TypePersonne.PHYSIQUE
                    );

            Object result = commandGateway.send(command)
                    .get(15, TimeUnit.SECONDS);

            if (!id.equals(result)) {
                throw new IllegalStateException(
                        "Identifiant incorrect"
                );
            }

            System.out.println(
                    "Beneficiaire cree : " + result
            );

            System.out.println(
                    "TEST RIB VALIDE : OK"
            );

            // Vérification de l'événement dans Axon Server
            var events = eventStore.readEvents(id);

            BeneficiaireCreatedEvent expected =
                    new BeneficiaireCreatedEvent(
                            id,
                            command.getNom(),
                            command.getPrenom(),
                            command.getRib(),
                            command.getTypePersonne()
                    );

            if (!events.hasNext()
                    || !expected.equals(
                    events.next().getPayload())
                    || events.hasNext()) {
                throw new IllegalStateException(
                        "Evenement stocke incorrect"
                );
            }

            System.out.println(
                    "EVENT STORE : OK"
            );

            System.out.println(
                    "===== TEST 2 : RIB INVALIDE ====="
            );

            String invalidId = UUID.randomUUID().toString();

            try {

                commandGateway.send(
                        new CreateBeneficiaireCommand(
                                invalidId,
                                "Karimi",
                                "Sara",
                                "12345",
                                TypePersonne.PHYSIQUE
                        )
                ).get(15, TimeUnit.SECONDS);

                throw new IllegalStateException(
                        "ERREUR : RIB invalide accepte"
                );

            } catch (ExecutionException e) {

                if (e.getCause() == null
                        || e.getCause().getMessage() == null
                        || !e.getCause().getMessage()
                        .contains("RIB_INVALIDE")) {
                    throw e;
                }

                System.out.println(
                        "RIB invalide refuse correctement"
                );

                System.out.println(
                        "TEST RIB INVALIDE : OK"
                );
            }

            if (eventStore.readEvents(invalidId).hasNext()) {
                throw new IllegalStateException(
                        "Un evenement invalide a ete stocke"
                );
            }

            System.out.println(
                    "===== TOUS LES TESTS COMMAND OK ====="
            );
        };
    }
}
