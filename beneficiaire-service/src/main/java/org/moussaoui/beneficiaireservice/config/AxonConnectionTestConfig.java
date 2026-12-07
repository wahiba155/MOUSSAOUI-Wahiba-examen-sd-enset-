package org.moussaoui.beneficiaireservice.config;

import org.axonframework.axonserver.connector.AxonServerConnectionManager;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("test-axon")
public class AxonConnectionTestConfig {

    @Bean
    CommandLineRunner testAxonConnection(
            AxonServerConnectionManager connectionManager,
            CommandGateway commandGateway,
            QueryGateway queryGateway,
            EventStore eventStore) {

        return args -> {

            System.out.println("===== TEST AXON SERVER =====");

            connectionManager.getConnection("default");

            for (int i = 0; i < 30; i++) {
                if (connectionManager.isConnected("default")) {
                    break;
                }

                Thread.sleep(1000);
            }

            if (!connectionManager.isConnected("default")) {
                throw new IllegalStateException(
                        "ECHEC : Axon Server non connecte"
                );
            }

            System.out.println("Connexion Axon Server : OK");

            System.out.println("CommandGateway : "
                    + commandGateway.getClass().getSimpleName());

            System.out.println("QueryGateway : "
                    + queryGateway.getClass().getSimpleName());

            System.out.println("EventStore : "
                    + eventStore.getClass().getSimpleName());

            System.out.println("===== TEST AXON SERVER OK =====");
        };
    }
}