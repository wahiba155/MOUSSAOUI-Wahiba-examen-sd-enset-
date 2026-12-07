package org.moussaoui.virementservice.queries;

import lombok.RequiredArgsConstructor;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.moussaoui.virementservice.entities.Virement;
import org.moussaoui.virementservice.events.*;
import org.moussaoui.virementservice.repositories.VirementRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ProcessingGroup("virement-projection")
public class VirementEventHandler {

    private final VirementRepository repository;

    @EventHandler
    public void on(VirementCreatedEvent event) {

        Virement virement = Virement.builder()
                .id(event.getId())
                .beneficiaireId(event.getBeneficiaireId())
                .ribSource(event.getRibSource())
                .montant(event.getMontant())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .etat(event.getEtat())
                .build();

        repository.save(virement);

        System.out.println("PROJECTION CREATION OK : "
                + event.getId());
    }

    @EventHandler
    public void on(VirementEtatUpdatedEvent event) {

        Virement virement = repository.findById(event.getId())
                .orElseThrow();

        virement.setEtat(event.getNouvelEtat());

        repository.save(virement);

        System.out.println("PROJECTION ETAT OK : "
                + event.getNouvelEtat());
    }
}