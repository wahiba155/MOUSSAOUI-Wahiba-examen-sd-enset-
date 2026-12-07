package org.moussaoui.beneficiaireservice.queries;

import lombok.RequiredArgsConstructor;
import org.axonframework.queryhandling.QueryHandler;
import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.moussaoui.beneficiaireservice.repositories.BeneficiaireRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaireQueryHandler {

    private final BeneficiaireRepository repository;

    @QueryHandler
    public List<Beneficiaire> on(
            GetAllBeneficiairesQuery query) {

        return repository.findAll();
    }

    @QueryHandler
    public List<Beneficiaire> on(
            GetBeneficiaireByIdQuery query) {

        return repository.findById(query.getId())
                .stream()
                .toList();
    }
}