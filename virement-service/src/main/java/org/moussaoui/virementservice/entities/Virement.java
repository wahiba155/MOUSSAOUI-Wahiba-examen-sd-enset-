package org.moussaoui.virementservice.entities;

import jakarta.persistence.*;
import lombok.*;
import org.moussaoui.virementservice.enums.EtatVirement;
import org.moussaoui.virementservice.enums.TypeVirement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "virements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Virement {

    @Id
    private String id;

    @Column(nullable = false)
    private String beneficiaireId;

    @Column(nullable = false, length = 24)
    private String ribSource;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montant;

    private String description;

    @Column(name = "date_virement", nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeVirement type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatVirement etat;
}