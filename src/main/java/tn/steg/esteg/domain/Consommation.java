package tn.steg.esteg.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "consommation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consommation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idConsommation;

    private String mois; // e.g. "Jan", "Fév", "Mars", ...
    private Integer annee; // e.g. 2026
    private Long consommationElecKwh;
    private Long consommationGazM3;
    private BigDecimal montantTTC;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id")
    private Contrat contrat;
}
