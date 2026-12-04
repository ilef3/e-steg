package tn.steg.esteg;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.steg.esteg.domain.*;
import tn.steg.esteg.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final ContratRepository contratRepository;
    private final FactureRepository factureRepository;
    private final ConsommationRepository consommationRepository;
    private final ReclamationRepository reclamationRepository;

    public DataInitializer(ClientRepository clientRepository,
                           ContratRepository contratRepository,
                           FactureRepository factureRepository,
                           ConsommationRepository consommationRepository,
                           ReclamationRepository reclamationRepository) {
        this.clientRepository = clientRepository;
        this.contratRepository = contratRepository;
        this.factureRepository = factureRepository;
        this.consommationRepository = consommationRepository;
        this.reclamationRepository = reclamationRepository;
    }

    @Override
    public void run(String... args) {
        if (clientRepository.count() == 0) {
            // 1. Client démo
            Client client = Client.builder()
                    .nom("Trabelsi")
                    .prenom("Mohamed")
                    .email("mohamed.trabelsi@email.tn")
                    .motDePasse("steg2026")
                    .telephone("71 890 123")
                    .cin("08945123")
                    .role("CLIENT")
                    .dateInscription(LocalDate.of(2026, 1, 15))
                    .build();
            clientRepository.save(client);

            // 2. Contrat abonné
            Contrat contrat = Contrat.builder()
                    .numeroContrat("CT-782194")
                    .typeAbonnement("DOMESTIQUE")
                    .district("District Tunis Ville")
                    .adresseConsommation("15 Avenue Habib Bourguiba, 1001 Tunis")
                    .numeroCompteurElectricite("ELEC-98412")
                    .numeroCompteurGaz("GAZ-34105")
                    .puissanceSouscriteKva(5)
                    .client(client)
                    .build();
            contratRepository.save(contrat);

            // 3. Factures initiales
            Facture f1 = Facture.builder()
                    .numeroFacture("FAC-2026-0312")
                    .periodeFacturee("Février - Mars 2026")
                    .dateEmission(LocalDate.of(2026, 4, 1))
                    .dateEcheance(LocalDate.of(2026, 4, 25))
                    .statut(StatutFacture.PAYEE)
                    .indexAncienElec(11000L)
                    .indexNouveauElec(11240L)
                    .consommationElecKwh(240L)
                    .montantElecHT(new BigDecimal("42.120"))
                    .indexAncienGaz(4100L)
                    .indexNouveauGaz(4160L)
                    .consommationGazM3(60L)
                    .montantGazHT(new BigDecimal("17.160"))
                    .redevancesHT(new BigDecimal("6.500"))
                    .montantTVA(new BigDecimal("5.385"))
                    .contributionRtt(new BigDecimal("2.500"))
                    .timbreFiscal(new BigDecimal("1.000"))
                    .montantTotalTTC(new BigDecimal("74.665"))
                    .datePaiement(LocalDate.of(2026, 4, 10))
                    .modePaiement("CARTE_BANCAIRE")
                    .referencePaiement("STEG-PAY-98FA120B")
                    .contrat(contrat)
                    .build();
            factureRepository.save(f1);

            Facture f2 = Facture.builder()
                    .numeroFacture("FAC-2026-0589")
                    .periodeFacturee("Avril - Mai 2026")
                    .dateEmission(LocalDate.of(2026, 6, 1))
                    .dateEcheance(LocalDate.of(2026, 6, 25))
                    .statut(StatutFacture.PAYEE)
                    .indexAncienElec(11240L)
                    .indexNouveauElec(11520L)
                    .consommationElecKwh(280L)
                    .montantElecHT(new BigDecimal("50.840"))
                    .indexAncienGaz(4160L)
                    .indexNouveauGaz(4190L)
                    .consommationGazM3(30L)
                    .montantGazHT(new BigDecimal("6.930"))
                    .redevancesHT(new BigDecimal("6.500"))
                    .montantTVA(new BigDecimal("5.279"))
                    .contributionRtt(new BigDecimal("2.500"))
                    .timbreFiscal(new BigDecimal("1.000"))
                    .montantTotalTTC(new BigDecimal("73.049"))
                    .datePaiement(LocalDate.of(2026, 6, 12))
                    .modePaiement("E_DINAR")
                    .referencePaiement("STEG-PAY-33BC8821")
                    .contrat(contrat)
                    .build();
            factureRepository.save(f2);

            Facture f3 = Facture.builder()
                    .numeroFacture("FAC-2026-0812")
                    .periodeFacturee("Juin - Juillet 2026")
                    .dateEmission(LocalDate.of(2026, 8, 1))
                    .dateEcheance(LocalDate.of(2026, 8, 25))
                    .statut(StatutFacture.EN_ATTENTE)
                    .indexAncienElec(11520L)
                    .indexNouveauElec(11880L)
                    .consommationElecKwh(360L)
                    .montantElecHT(new BigDecimal("76.200"))
                    .indexAncienGaz(4190L)
                    .indexNouveauGaz(4215L)
                    .consommationGazM3(25L)
                    .montantGazHT(new BigDecimal("5.775"))
                    .redevancesHT(new BigDecimal("6.500"))
                    .montantTVA(new BigDecimal("6.973"))
                    .contributionRtt(new BigDecimal("2.500"))
                    .timbreFiscal(new BigDecimal("1.000"))
                    .montantTotalTTC(new BigDecimal("98.948"))
                    .contrat(contrat)
                    .build();
            factureRepository.save(f3);

            // 4. Historique de Consommation pour graphiques (10 mois)
            String[] moisArr = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sept", "Oct"};
            long[] elecArr = {240, 210, 190, 230, 280, 340, 420, 450, 310, 260};
            long[] gazArr = {80, 75, 60, 45, 30, 25, 20, 18, 28, 42};

            for (int i = 0; i < moisArr.length; i++) {
                Consommation c = Consommation.builder()
                        .mois(moisArr[i])
                        .annee(2026)
                        .consommationElecKwh(elecArr[i])
                        .consommationGazM3(gazArr[i])
                        .contrat(contrat)
                        .build();
                consommationRepository.save(c);
            }

            // 5. Réclamation exemple
            Reclamation rec = Reclamation.builder()
                    .numeroReclamation("REC-2026-9124")
                    .type(TypeReclamation.COMPTEUR_DEFECTUEUX)
                    .sujet("Affichage numérique compteur électricité faible")
                    .description("L'afficheur numérique du compteur ELEC-98412 scintille et devient difficile à lire en soirée.")
                    .statut(StatutReclamation.EN_COURS)
                    .dateCreation(LocalDateTime.now().minusDays(3))
                    .reponseService("Une équipe technique du District Tunis Ville est programmée pour vérification sous 48h.")
                    .client(client)
                    .contrat(contrat)
                    .build();
            reclamationRepository.save(rec);
        }
    }
}
