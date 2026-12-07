
package org.moussaoui.beneficiaireservice;

import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;
import org.moussaoui.beneficiaireservice.repositories.BeneficiaireRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.UUID;

@SpringBootApplication
public class BeneficiaireServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                BeneficiaireServiceApplication.class, args
        );
    }

    @Bean
    @Profile("test-model")
    CommandLineRunner start(
            BeneficiaireRepository beneficiaireRepository
    ) {
        return args -> {

            System.out.println("===== TEST CREATION =====");

            Beneficiaire b1 = Beneficiaire.builder()
                    .id(UUID.randomUUID().toString())
                    .nom("Alami")
                    .prenom("Ahmed")
                    .rib("123456789012345678901234")
                    .typePersonne(TypePersonne.PHYSIQUE)
                    .build();

            Beneficiaire b2 = Beneficiaire.builder()
                    .id(UUID.randomUUID().toString())
                    .nom("Entreprise ABC")
                    .prenom("Direction")
                    .rib("987654321098765432109876")
                    .typePersonne(TypePersonne.MORALE)
                    .build();

            beneficiaireRepository.save(b1);
            beneficiaireRepository.save(b2);

            System.out.println("===== TEST FIND ALL =====");

            beneficiaireRepository.findAll()
                    .forEach(System.out::println);

            System.out.println("===== TEST FIND BY ID =====");

            Beneficiaire beneficiaire =
                    beneficiaireRepository.findById(b1.getId())
                            .orElseThrow();

            System.out.println(beneficiaire);

            System.out.println("===== TEST COUNT =====");

            long count = beneficiaireRepository.count();

            System.out.println("Nombre de beneficiaires : " + count);

            if (count != 2
                    || !beneficiaire.getNom().equals("Alami")
                    || beneficiaire.getTypePersonne()
                    != TypePersonne.PHYSIQUE) {

                throw new IllegalStateException(
                        "TEST MODELE ECHEC"
                );
            }

            System.out.println("===== TEST MODELE OK =====");
        };
    }
}
