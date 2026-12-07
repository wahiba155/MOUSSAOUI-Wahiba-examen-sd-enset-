
package org.moussaoui.beneficiaireservice.repositories;

import org.moussaoui.beneficiaireservice.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaireRepository
        extends JpaRepository<Beneficiaire, String> {

}
