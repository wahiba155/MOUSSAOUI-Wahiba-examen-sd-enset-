package org.moussaoui.virementservice.repositories;

import org.moussaoui.virementservice.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VirementRepository
        extends JpaRepository<Virement, String> {
}