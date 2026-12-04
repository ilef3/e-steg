package tn.steg.esteg.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.steg.esteg.domain.*;
import tn.steg.esteg.repository.ContratRepository;
import tn.steg.esteg.service.FactureService;
import tn.steg.esteg.service.PdfFactureService;
import tn.steg.esteg.service.StegCalculService;

import java.util.List;

@Controller
@RequestMapping("/factures")
public class FactureController {

    private final FactureService factureService;
    private final PdfFactureService pdfFactureService;
    private final ContratRepository contratRepository;
    private final StegCalculService stegCalculService;

    public FactureController(FactureService factureService,
                             PdfFactureService pdfFactureService,
                             ContratRepository contratRepository,
                             StegCalculService stegCalculService) {
        this.factureService = factureService;
        this.pdfFactureService = pdfFactureService;
        this.contratRepository = contratRepository;
        this.stegCalculService = stegCalculService;
    }

    @GetMapping
    public String listeFactures(@RequestParam(required = false) StatutFacture statut,
                                @RequestParam(required = false) String keyword,
                                HttpSession session,
                                Model model) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        List<Facture> factures = factureService.searchFactures(client.getIdClient(), statut, keyword);
        List<Contrat> contrats = contratRepository.findByClient_IdClient(client.getIdClient());

        model.addAttribute("factures", factures);
        model.addAttribute("contrats", contrats);
        model.addAttribute("selectedStatut", statut);
        model.addAttribute("keyword", keyword);
        return "factures";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> telechargerPdf(@PathVariable Long id, HttpSession session) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return ResponseEntity.status(401).build();

        Facture f = factureService.getFactureById(id);
        byte[] pdfBytes = pdfFactureService.genererFacturePdf(f);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"Facture_STEG_" + f.getNumeroFacture() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{id}/payer")
    public String payerFacture(@PathVariable Long id,
                               @RequestParam(defaultValue = "CARTE_BANCAIRE") String modePaiement,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        try {
            Facture f = factureService.payerFacture(id, modePaiement);
            redirectAttributes.addFlashAttribute("success",
                    "Paiement validé avec succès pour la facture " + f.getNumeroFacture() + " (" + f.getMontantTotalTTC() + " DT). Réf transaction: " + f.getReferencePaiement());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors du paiement: " + e.getMessage());
        }
        return "redirect:/factures";
    }

    @GetMapping("/simuler")
    public String simulateurPage(HttpSession session, Model model) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        List<Contrat> contrats = contratRepository.findByClient_IdClient(client.getIdClient());
        model.addAttribute("contrats", contrats);
        return "simulateur";
    }

    @PostMapping("/simuler")
    public String calculerEtCreerFacture(@RequestParam Long contratId,
                                         @RequestParam String periode,
                                         @RequestParam long indexAncienElec,
                                         @RequestParam long indexNouveauElec,
                                         @RequestParam long indexAncienGaz,
                                         @RequestParam long indexNouveauGaz,
                                         HttpSession session,
                                         RedirectAttributes redirectAttributes) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        try {
            Facture f = factureService.creerFactureCalculee(contratId, periode,
                    indexAncienElec, indexNouveauElec, indexAncienGaz, indexNouveauGaz);
            redirectAttributes.addFlashAttribute("success",
                    "Nouvelle facture " + f.getNumeroFacture() + " générée avec succès ! Montant TTC: " + f.getMontantTotalTTC() + " DT.");
            return "redirect:/factures";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors du calcul: " + e.getMessage());
            return "redirect:/factures/simuler";
        }
    }
}
