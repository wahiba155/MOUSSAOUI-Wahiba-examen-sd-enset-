package org.moussaoui.beneficiaireservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.moussaoui.beneficiaireservice.commands.CreateBeneficiaireCommand;
import org.moussaoui.beneficiaireservice.dto.CreateBeneficiaireRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/api/beneficiaires")
@RequiredArgsConstructor
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public ResponseEntity<?> createBeneficiaire(
            @Valid @RequestBody CreateBeneficiaireRequest request
    ) throws InterruptedException {

        String id = UUID.randomUUID().toString();

        try {

            commandGateway.send(
                    new CreateBeneficiaireCommand(
                            id,
                            request.getNom(),
                            request.getPrenom(),
                            request.getRib(),
                            request.getTypePersonne()
                    )
            ).get(15, TimeUnit.SECONDS);

            return ResponseEntity
                    .created(URI.create("/api/beneficiaires/" + id))
                    .body(Map.of(
                            "id", id,
                            "message", "Beneficiaire cree avec succes"
                    ));

        } catch (ExecutionException e) {

            Throwable cause = e;

            while (cause != null) {

                if (cause.getMessage() != null
                        && cause.getMessage().contains("RIB_INVALIDE")) {

                    return ResponseEntity.badRequest()
                            .body(Map.of(
                                    "message", "RIB_INVALIDE"
                            ));
                }

                cause = cause.getCause();
            }

            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "message", "Erreur Axon"
                    ));

        } catch (TimeoutException e) {

            return ResponseEntity.status(504)
                    .body(Map.of(
                            "message", "Delai de traitement depasse"
                    ));
        }
    }
}