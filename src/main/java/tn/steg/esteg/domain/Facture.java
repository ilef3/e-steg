package tn.steg.esteg.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "facture")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFacture;

    @Column(nullable = false, unique = true)
    private String numeroFacture; // e.g. "FAC-2026-0812"

    private LocalDate dateEmission;
    private LocalDate dateEcheance;
    private String periodeFacturee; // e.g. "Juin - Juillet 2026"

    // Electricite
    private Long indexAncienElec;
    private Long indexNouveauElec;
    private Long consommationElecKwh;
    private BigDecimal montantElecHT;

    // Gaz
    private Long indexAncienGaz;
    private Long indexNouveauGaz;
    private Long consommationGazM3;
    private BigDecimal montantGazHT;

    // Redevances et Taxes
    private BigDecimal redevancesHT;
    private BigDecimal montantTVA;
    private BigDecimal contributionRtt; // Redevance Télévision Tunisienne
    private BigDecimal timbreFiscal;
    private BigDecimal montantTotalTTC;

    // Statut & Paiement
    @Enumerated(EnumType.STRING)
    private StatutFacture statut;

    private LocalDate datePaiement;
    private String modePaiement; // CARTE_BANCAIRE, E_DINAR
    private String referencePaiement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id")
    private Contrat contrat;
}
