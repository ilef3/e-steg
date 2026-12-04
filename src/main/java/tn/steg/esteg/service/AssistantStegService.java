package tn.steg.esteg.service;

import org.springframework.stereotype.Service;

@Service
public class AssistantStegService {

    public String repondre(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "Bonjour ! Je suis l'Assistant e-STEG. Comment puis-je vous aider aujourd'hui concernant vos factures, paiements ou contrats ?";
        }
        String q = question.toLowerCase();

        if (q.contains("payer") || q.contains("paiement") || q.contains("carte") || q.contains("dinar")) {
            return "Pour régler votre facture en ligne, rendez-vous sur l'onglet **Mes Factures**, cliquez sur le bouton **Payer** à côté de votre facture en attente, puis choisissez votre mode de règlement (Carte Bancaire nationale ou carte e-Dinar de la Poste Tunisienne). Le paiement est instantané et sécurisé.";
        } else if (q.contains("calcul") || q.contains("palier") || q.contains("tranche") || q.contains("tarif") || q.contains("prix")) {
            return "La tarification STEG est progressive par tranches :\n" +
                   "• **Électricité** : Tranche 1 (1-50 kWh) à 0.075 DT, Tranche 2 (51-100 kWh) à 0.108 DT, Tranche 3 (101-200 kWh) à 0.176 DT, Tranche 4 (201-300 kWh) à 0.218 DT, au-delà à 0.350 DT.\n" +
                   "• **Gaz** : Jusqu'à 30 m³ à 0.231 DT, de 31 à 60 m³ à 0.341 DT, au-delà à 0.495 DT.\n" +
                   "À cela s'ajoutent les redevances fixes, la TVA (7% et 19%), la redevance RTT et le timbre fiscal.";
        } else if (q.contains("reclamation") || q.contains("panne") || q.contains("fuite") || q.contains("coupure") || q.contains("compteur")) {
            return "En cas de panne, fuite de gaz ou contestation de relevé, accédez au menu **Réclamations** pour déposer une demande détaillée. Notre équipe technique de votre district traitera votre requête dans un délai de 24h à 48h. En cas d'urgence gaz, composez le **71 341 311**.";
        } else if (q.contains("pdf") || q.contains("telecharger") || q.contains("imprimer")) {
            return "Vous pouvez télécharger vos factures au format PDF certifié en cliquant sur l'icône **PDF** sur n'importe quelle facture dans votre historique. Ce document officiel est valable auprès des administrations.";
        } else if (q.contains("bonjour") || q.contains("salut") || q.contains("salam")) {
            return "Bonjour ! Bienvenue sur l'Espace Client e-STEG. Je peux vous renseigner sur vos factures, vos démarches de paiement, vos réclamations et vos contrats.";
        } else {
            return "Merci pour votre message. Vous pouvez consulter vos factures en cours, régler en ligne par carte bancaire ou e-Dinar, ou soumettre une réclamation technique depuis votre espace.";
        }
    }
}
