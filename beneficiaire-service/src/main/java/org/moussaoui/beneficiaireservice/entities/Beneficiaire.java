package org.moussaoui.beneficiaireservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.moussaoui.beneficiaireservice.enums.TypePersonne;

@Entity
@Table(name = "beneficiaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Beneficiaire {

    @Id
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypePersonne typePersonne;
}