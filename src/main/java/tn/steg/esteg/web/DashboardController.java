package tn.steg.esteg.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.steg.esteg.domain.*;
import tn.steg.esteg.repository.ConsommationRepository;
import tn.steg.esteg.repository.ContratRepository;
import tn.steg.esteg.service.FactureService;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final ContratRepository contratRepository;
    private final FactureService factureService;
    private final ConsommationRepository consommationRepository;

    public DashboardController(ContratRepository contratRepository,
                               FactureService factureService,
                               ConsommationRepository consommationRepository) {
        this.contratRepository = contratRepository;
        this.factureService = factureService;
        this.consommationRepository = consommationRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) {
            return "redirect:/?action=login";
        }

        List<Contrat> contrats = contratRepository.findByClient_IdClient(client.getIdClient());
        List<Facture> factures = factureService.getFacturesByClient(client.getIdClient());
        List<Consommation> consommations = consommationRepository.findByContrat_Client_IdClientOrderByAnneeAsc(client.getIdClient());

        // Calculs résumés
        BigDecimal totalImpaye = BigDecimal.ZERO;
        long facturesEnAttente = 0;
        long facturesPayees = 0;

        for (Facture f : factures) {
            if (f.getStatut() == StatutFacture.EN_ATTENTE || f.getStatut() == StatutFacture.EN_RETARD) {
                totalImpaye = totalImpaye.add(f.getMontantTotalTTC());
                facturesEnAttente++;
            } else if (f.getStatut() == StatutFacture.PAYEE) {
                facturesPayees++;
            }
        }

        model.addAttribute("client", client);
        model.addAttribute("contrats", contrats);
        model.addAttribute("factures", factures);
        model.addAttribute("consommations", consommations);
        model.addAttribute("totalImpaye", totalImpaye);
        model.addAttribute("facturesEnAttente", facturesEnAttente);
        model.addAttribute("facturesPayees", facturesPayees);

        return "dashboard";
    }
}
