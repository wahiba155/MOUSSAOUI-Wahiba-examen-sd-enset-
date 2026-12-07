package org.moussaoui.beneficiaireservice.controllers;

import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.moussaoui.beneficiaireservice.queries.GetAllBeneficiairesQuery;
import org.moussaoui.beneficiaireservice.queries.GetBeneficiaireByIdQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaires")
@RequiredArgsConstructor
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Beneficiaire>>
    getAllBeneficiaires() {

        return queryGateway.query(
                new GetAllBeneficiairesQuery(),
                ResponseTypes.multipleInstancesOf(
                        Beneficiaire.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<Beneficiaire>>
    getBeneficiaireById(@PathVariable String id) {

        return queryGateway.query(
                new GetBeneficiaireByIdQuery(id),
                ResponseTypes.multipleInstancesOf(
                        Beneficiaire.class)
        ).thenApply(result -> {

            if (result.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(result.get(0));
        });
    }
}