package org.moussaoui.beneficiaireservice.queries;

import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.moussaoui.beneficiaireservice.events.BeneficiaireCreatedEvent;
import org.moussaoui.beneficiaireservice.repositories.BeneficiaireRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ProcessingGroup("beneficiaire-projection")
public class BeneficiaireEventHandler {

    private final BeneficiaireRepository repository;

    @EventHandler
    public void on(BeneficiaireCreatedEvent event) {

        Beneficiaire beneficiaire = Beneficiaire.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .typePersonne(event.getTypePersonne())
                .build();

        repository.save(beneficiaire);

        System.out.println("PROJECTION H2 OK : " + event.getId());
    }
}