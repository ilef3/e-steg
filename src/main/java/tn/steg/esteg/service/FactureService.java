package tn.steg.esteg.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.steg.esteg.domain.*;
import tn.steg.esteg.repository.ContratRepository;
import tn.steg.esteg.repository.FactureRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class FactureService {

    private final FactureRepository factureRepository;
    private final ContratRepository contratRepository;
    private final StegCalculService stegCalculService;

    public FactureService(FactureRepository factureRepository,
                          ContratRepository contratRepository,
                          StegCalculService stegCalculService) {
        this.factureRepository = factureRepository;
        this.contratRepository = contratRepository;
        this.stegCalculService = stegCalculService;
    }

    public List<Facture> getFacturesByClient(Long clientId) {
        return factureRepository.findByContrat_Client_IdClientOrderByDateEmissionDesc(clientId);
    }

    public List<Facture> searchFactures(Long clientId, StatutFacture statut, String keyword) {
        List<Facture> list = factureRepository.findByContrat_Client_IdClientOrderByDateEmissionDesc(clientId);
        return list.stream()
                .filter(f -> statut == null || f.getStatut() == statut)
                .filter(f -> {
                    if (keyword == null || keyword.trim().isEmpty()) return true;
                    String kw = keyword.toLowerCase().trim();
                    boolean matchNum = f.getNumeroFacture() != null && f.getNumeroFacture().toLowerCase().contains(kw);
                    boolean matchPeriode = f.getPeriodeFacturee() != null && f.getPeriodeFacturee().toLowerCase().contains(kw);
                    boolean matchContrat = f.getContrat() != null && f.getContrat().getNumeroContrat() != null && f.getContrat().getNumeroContrat().toLowerCase().contains(kw);
                    return matchNum || matchPeriode || matchContrat;
                })
                .toList();
    }

    public Facture getFactureById(Long idFacture) {
        return factureRepository.findById(idFacture)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable avec l'ID: " + idFacture));
    }

    @Transactional
    public Facture payerFacture(Long idFacture, String modePaiement) {
        Facture f = getFactureById(idFacture);
        if (f.getStatut() == StatutFacture.PAYEE) {
            throw new IllegalStateException("Cette facture est déjà payée.");
        }
        f.setStatut(StatutFacture.PAYEE);
        f.setDatePaiement(LocalDate.now());
        f.setModePaiement(modePaiement != null ? modePaiement : "CARTE_BANCAIRE");
        f.setReferencePaiement("STEG-PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return factureRepository.save(f);
    }

    @Transactional
    public Facture creerFactureCalculee(Long contratId, String periode,
                                       long indexAncienElec, long indexNouvElec,
                                       long indexAncienGaz, long indexNouvGaz) {

        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(() -> new IllegalArgumentException("Contrat introuvable: " + contratId));

        StegCalculService.ResultatCalculSteg calcul = stegCalculService.calculerFacture(
                indexAncienElec, indexNouvElec, indexAncienGaz, indexNouvGaz);

        String numFacture = "FAC-2026-" + String.format("%04d", (int)(Math.random() * 9000 + 1000));

        Facture facture = Facture.builder()
                .numeroFacture(numFacture)
                .periodeFacturee(periode)
                .dateEmission(LocalDate.now())
                .dateEcheance(LocalDate.now().plusDays(21))
                .statut(StatutFacture.EN_ATTENTE)
                .indexAncienElec(indexAncienElec)
                .indexNouveauElec(indexNouvElec)
                .consommationElecKwh(calcul.getConsommationElecKwh())
                .montantElecHT(calcul.getMontantElecHT())
                .indexAncienGaz(indexAncienGaz)
                .indexNouveauGaz(indexNouvGaz)
                .consommationGazM3(calcul.getConsommationGazM3())
                .montantGazHT(calcul.getMontantGazHT())
                .redevancesHT(calcul.getRedevancesFixesHT())
                .montantTVA(calcul.getMontantTVA())
                .contributionRtt(calcul.getContributionRtt())
                .timbreFiscal(calcul.getTimbreFiscal())
                .montantTotalTTC(calcul.getTotalTTC())
                .contrat(contrat)
                .build();

        return factureRepository.save(facture);
    }
}
