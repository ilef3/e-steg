package tn.steg.esteg.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reclamation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReclamation;

    @Column(nullable = false, unique = true)
    private String numeroReclamation; // e.g. "REC-94102"

    @Enumerated(EnumType.STRING)
    private TypeReclamation type;

    private String sujet;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private StatutReclamation statut;

    private LocalDateTime dateCreation;

    @Column(length = 2000)
    private String reponseService;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id")
    private Contrat contrat;
}
