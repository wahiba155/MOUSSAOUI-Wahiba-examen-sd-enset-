
package org.moussaoui.virementservice.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.modelling.command.AggregateNotFoundException;

import org.moussaoui.virementservice.commands.*;
import org.moussaoui.virementservice.dto.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/virements")
@RequiredArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;

    // =====================================
    // CREATION D'UN VIREMENT
    // =====================================

    @PostMapping
    public ResponseEntity<?> createVirement(
            @Valid @RequestBody CreateVirementRequest request) {

        String id = UUID.randomUUID().toString();

        CreateVirementCommand command =
                new CreateVirementCommand(
                        id,
                        request.getBeneficiaireId(),
                        request.getRibSource(),
                        request.getMontant(),
                        request.getDescription(),
                        LocalDateTime.now(),
                        request.getType()
                );

        return executer(command, () ->
                ResponseEntity
                        .created(URI.create("/api/virements/" + id))
                        .body(Map.of(
                                "id", id,
                                "message", "Virement cree",
                                "etat", "PENDING"
                        )));
    }

    // =====================================
    // MODIFICATION DE L'ETAT
    // =====================================

    @PatchMapping("/{id}/etat")
    public ResponseEntity<?> updateEtat(
            @PathVariable("id") String id,
            @Valid @RequestBody UpdateEtatVirementRequest request) {

        UpdateEtatVirementCommand command =
                new UpdateEtatVirementCommand(
                        id,
                        request.getNouvelEtat()
                );

        return executer(command, () ->
                ResponseEntity.ok(Map.of(
                        "id", id,
                        "message", "Etat modifie",
                        "etat", request.getNouvelEtat().name()
                )));
    }

    // =====================================
    // EXECUTION ET GESTION DES ERREURS
    // =====================================

    private ResponseEntity<?> executer(
            Object command,
            Supplier<ResponseEntity<?>> succes) {

        try {

            commandGateway.send(command)
                    .get(15, TimeUnit.SECONDS);

            return succes.get();

        } catch (ExecutionException e) {

            Throwable cause = e;

            while (cause != null) {

                if (cause instanceof AggregateNotFoundException) {

                    return ResponseEntity.status(404)
                            .body(Map.of(
                                    "message",
                                    "VIREMENT_INTROUVABLE"));
                }

                String message = cause.getMessage();

                if (message != null) {

                    for (String erreur : new String[]{
                            "MONTANT_INVALIDE",
                            "SOLDE_INSUFFISANT",
                            "BENEFICIAIRE_INVALIDE",
                            "RIB_SOURCE_INVALIDE",
                            "DONNEES_INVALIDES",
                            "DESCRIPTION_INVALIDE",
                            "TRANSITION_INTERDITE"
                    }) {

                        if (message.contains(erreur)) {

                            int status =
                                    erreur.equals("TRANSITION_INTERDITE")
                                            ? 409 : 400;

                            return ResponseEntity.status(status)
                                    .body(Map.of(
                                            "message", erreur));
                        }
                    }
                }

                cause = cause.getCause();
            }

            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "message", "Erreur Axon"));

        } catch (TimeoutException e) {

            return ResponseEntity.status(504)
                    .body(Map.of(
                            "message",
                            "Delai de traitement depasse"));

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return ResponseEntity.status(503)
                    .body(Map.of(
                            "message",
                            "Traitement interrompu"));
        }
    }
}
