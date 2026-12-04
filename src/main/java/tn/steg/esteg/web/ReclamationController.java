package tn.steg.esteg.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.steg.esteg.domain.*;
import tn.steg.esteg.repository.ContratRepository;
import tn.steg.esteg.repository.ReclamationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/reclamations")
public class ReclamationController {

    private final ReclamationRepository reclamationRepository;
    private final ContratRepository contratRepository;

    public ReclamationController(ReclamationRepository reclamationRepository,
                                 ContratRepository contratRepository) {
        this.reclamationRepository = reclamationRepository;
        this.contratRepository = contratRepository;
    }

    @GetMapping
    public String listeReclamations(HttpSession session, Model model) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        List<Reclamation> reclamations = reclamationRepository.findByClient_IdClientOrderByDateCreationDesc(client.getIdClient());
        List<Contrat> contrats = contratRepository.findByClient_IdClient(client.getIdClient());

        model.addAttribute("reclamations", reclamations);
        model.addAttribute("contrats", contrats);
        return "reclamations";
    }

    @PostMapping("/creer")
    public String creerReclamation(@RequestParam Long contratId,
                                   @RequestParam TypeReclamation type,
                                   @RequestParam String sujet,
                                   @RequestParam String description,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Client client = (Client) session.getAttribute("loggedClient");
        if (client == null) return "redirect:/?action=login";

        Contrat contrat = contratRepository.findById(contratId).orElse(null);
        String numRec = "REC-" + (int)(Math.random() * 90000 + 10000);

        Reclamation rec = Reclamation.builder()
                .numeroReclamation(numRec)
                .type(type)
                .sujet(sujet)
                .description(description)
                .statut(StatutReclamation.NOUVELLE)
                .dateCreation(LocalDateTime.now())
                .reponseService("Votre demande a été transmise aux services techniques du district. Traitement sous 48h.")
                .client(client)
                .contrat(contrat)
                .build();

        reclamationRepository.save(rec);
        redirectAttributes.addFlashAttribute("success", "Votre réclamation n° " + numRec + " a été enregistrée avec succès.");
        return "redirect:/reclamations";
    }
}
