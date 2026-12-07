package org.moussaoui.virementservice.config;

import org.moussaoui.virementservice.entities.Virement;
import org.moussaoui.virementservice.enums.EtatVirement;
import org.moussaoui.virementservice.enums.TypeVirement;
import org.moussaoui.virementservice.repositories.VirementRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
@Profile("test-model")
public class VirementModelTestConfig {

    @Bean
    CommandLineRunner testModel(VirementRepository repository) {

        return args -> {

            String id = UUID.randomUUID().toString();

            Virement virement = Virement.builder()
                    .id(id)
                    .beneficiaireId("BENEFICIAIRE-TEST")
                    .ribSource("123456789012345678901234")
                    .montant(new BigDecimal("1500.00"))
                    .description("Test de virement")
                    .date(LocalDateTime.now())
                    .type(TypeVirement.NORMAL)
                    .etat(EtatVirement.PENDING)
                    .build();

            repository.saveAndFlush(virement);

            Virement result = repository.findById(id)
                    .orElseThrow();

            if (result.getMontant().compareTo(
                    new BigDecimal("1500.00")) != 0
                    || result.getEtat() != EtatVirement.PENDING) {

                throw new IllegalStateException(
                        "TEST MODELE ECHEC");
            }

            System.out.println(result);
            System.out.println("SAVE : OK");
            System.out.println("FIND BY ID : OK");
            System.out.println("===== TEST MODELE VIREMENT OK =====");
        };
    }
}