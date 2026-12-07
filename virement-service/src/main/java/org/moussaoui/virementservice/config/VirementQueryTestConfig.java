package org.moussaoui.virementservice.config;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.moussaoui.virementservice.commands.*;
import org.moussaoui.virementservice.entities.Virement;
import org.moussaoui.virementservice.enums.*;
import org.moussaoui.virementservice.queries.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile("test-query")
public class VirementQueryTestConfig {

    @Bean
    CommandLineRunner testQueries(
            CommandGateway commandGateway,
            QueryGateway queryGateway) {

        return args -> {

            String id = UUID.randomUUID().toString();

            commandGateway.send(
                    new CreateVirementCommand(
                            id,
                            "BENEFICIAIRE-TEST",
                            "123456789012345678901234",
                            new BigDecimal("1500"),
                            "Test CQRS",
                            LocalDateTime.now(),
                            TypeVirement.NORMAL
                    )
            ).get(15, TimeUnit.SECONDS);

            attendreEtat(queryGateway, id, EtatVirement.PENDING);

            System.out.println("CREATION ET PROJECTION : OK");

            commandGateway.send(
                    new UpdateEtatVirementCommand(
                            id, EtatVirement.EXECUTED)
            ).get(15, TimeUnit.SECONDS);

            attendreEtat(queryGateway, id, EtatVirement.EXECUTED);

            System.out.println("CHANGEMENT ETAT : OK");

            List<Virement> virements = queryGateway.query(
                    new GetAllVirementsQuery(),
                    ResponseTypes.multipleInstancesOf(Virement.class)
            ).get(10, TimeUnit.SECONDS);

            virements.forEach(System.out::println);

            if (virements.stream()
                    .noneMatch(v -> id.equals(v.getId()))) {

                throw new IllegalStateException("QUERY ECHEC");
            }

            System.out.println("QUERY FIND ALL : OK");
            System.out.println("===== TEST CQRS VIREMENT OK =====");
        };
    }

    private void attendreEtat(
            QueryGateway gateway,
            String id,
            EtatVirement etat) throws Exception {

        for (int i = 0; i < 30; i++) {

            List<Virement> result = gateway.query(
                    new GetVirementByIdQuery(id),
                    ResponseTypes.multipleInstancesOf(Virement.class)
            ).get(5, TimeUnit.SECONDS);

            if (result.size() == 1
                    && result.get(0).getEtat() == etat) {

                System.out.println(result.get(0));
                return;
            }

            Thread.sleep(500);
        }

        throw new IllegalStateException("PROJECTION ECHEC");
    }
}