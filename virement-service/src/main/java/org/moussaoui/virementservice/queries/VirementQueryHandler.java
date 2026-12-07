package org.moussaoui.virementservice.queries;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.moussaoui.virementservice.entities.Virement;
import org.moussaoui.virementservice.repositories.VirementRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VirementQueryHandler {

    private final VirementRepository repository;

    @QueryHandler
    public List<Virement> on(GetAllVirementsQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public List<Virement> on(GetVirementByIdQuery query) {
        return repository.findById(query.getId())
                .stream()
                .toList();
    }
}