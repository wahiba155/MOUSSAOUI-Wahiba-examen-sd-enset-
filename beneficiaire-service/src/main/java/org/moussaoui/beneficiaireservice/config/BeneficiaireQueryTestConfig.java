package org.moussaoui.beneficiaireservice.config;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.moussaoui.beneficiaireservice.commands.CreateBeneficiaireCommand;
import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;
import org.moussaoui.beneficiaireservice.queries.GetAllBeneficiairesQuery;
import org.moussaoui.beneficiaireservice.queries.GetBeneficiaireByIdQuery;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Configuration
@Profile("test-query")
public class BeneficiaireQueryTestConfig {

    @Bean
    CommandLineRunner testQueries(
            CommandGateway commandGateway,
            QueryGateway queryGateway) {

        return args -> {

            String id = UUID.randomUUID().toString();

            commandGateway.send(
                    new CreateBeneficiaireCommand(
                            id,
                            "Bennani",
                            "Sara",
                            "111122223333444455556666",
                            TypePersonne.PHYSIQUE
                    )
            ).get(15, TimeUnit.SECONDS);

            System.out.println("COMMAND : OK");

            // Attendre la projection dans H2
            List<Beneficiaire> result = List.of();

            for (int i = 0; i < 20; i++) {

                result = queryGateway.query(
                        new GetBeneficiaireByIdQuery(id),
                        ResponseTypes.multipleInstancesOf(
                                Beneficiaire.class)
                ).get(5, TimeUnit.SECONDS);

                if (!result.isEmpty()) {
                    break;
                }

                Thread.sleep(500);
            }

            if (result.size() != 1
                    || !"Bennani".equals(result.get(0).getNom())) {

                throw new IllegalStateException(
                        "TEST PROJECTION ECHEC");
            }

            System.out.println("PROJECTION H2 : OK");
            System.out.println("QUERY BY ID : OK");

            List<Beneficiaire> beneficiaires =
                    queryGateway.query(
                            new GetAllBeneficiairesQuery(),
                            ResponseTypes.multipleInstancesOf(
                                    Beneficiaire.class)
                    ).get(10, TimeUnit.SECONDS);

            beneficiaires.forEach(System.out::println);

            if (beneficiaires.stream()
                    .noneMatch(b -> id.equals(b.getId()))) {

                throw new IllegalStateException(
                        "TEST FIND ALL ECHEC");
            }

            System.out.println("QUERY FIND ALL : OK");
            System.out.println("===== TEST CQRS OK =====");
        };
    }
}