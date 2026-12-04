package tn.steg.esteg.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contrat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idContrat;

    @Column(nullable = false, unique = true)
    private String numeroContrat; // e.g. "CT-782194"

    private String typeAbonnement; // DOMESTIQUE, PROFESSIONNEL

    private String district; // "District Tunis Nord", "District Sfax", etc.

    private String adresseConsommation;

    private String numeroCompteurElectricite;

    private String numeroCompteurGaz;

    private Integer puissanceSouscriteKva; // e.g. 5, 10

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Facture> factures = new ArrayList<>();

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<Consommation> consommations = new ArrayList<>();
}
