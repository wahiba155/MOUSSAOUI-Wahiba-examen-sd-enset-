package org.moussaoui.virementservice.controllers;

import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;

import org.moussaoui.virementservice.entities.Virement;
import org.moussaoui.virementservice.queries.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements")
@RequiredArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public CompletableFuture<List<Virement>> getAllVirements() {

        return queryGateway.query(
                new GetAllVirementsQuery(),
                ResponseTypes.multipleInstancesOf(
                        Virement.class)
        );
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<Virement>>
    getVirementById(@PathVariable("id") String id) {

        return queryGateway.query(
                new GetVirementByIdQuery(id),
                ResponseTypes.multipleInstancesOf(
                        Virement.class)
        ).thenApply(result -> {

            if (result.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(result.get(0));
        });
    }
}