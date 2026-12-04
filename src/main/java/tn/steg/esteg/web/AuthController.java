package tn.steg.esteg.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.steg.esteg.domain.Client;
import tn.steg.esteg.domain.Contrat;
import tn.steg.esteg.repository.ContratRepository;
import tn.steg.esteg.service.ClientService;
import tn.steg.esteg.service.FactureService;

import java.util.Optional;

@Controller
public class AuthController {

    private final ClientService clientService;
    private final ContratRepository contratRepository;
    private final FactureService factureService;

    public AuthController(ClientService clientService,
                          ContratRepository contratRepository,
                          FactureService factureService) {
        this.clientService = clientService;
        this.contratRepository = contratRepository;
        this.factureService = factureService;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        if (session.getAttribute("loggedClient") != null) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("loggedClient") != null) {
            return "redirect:/dashboard";
        }
        return "redirect:/?action=login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String email,
                              @RequestParam String motDePasse,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        Optional<Client> clientOpt = clientService.authentifier(email, motDePasse);
        if (clientOpt.isPresent()) {
            session.setAttribute("loggedClient", clientOpt.get());
            return "redirect:/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("error", "Identifiants incorrects. Veuillez vérifier votre adresse e-mail et mot de passe.");
            return "redirect:/?action=login";
        }
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam String nom,
                                 @RequestParam String prenom,
                                 @RequestParam String email,
                                 @RequestParam String motDePasse,
                                 @RequestParam String telephone,
                                 @RequestParam String cin,
                                 @RequestParam(required = false, defaultValue = "District Tunis Ville") String district,
                                 @RequestParam(required = false, defaultValue = "Avenue Habib Bourguiba, Tunis") String adresse,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            Client c = clientService.inscrire(nom, prenom, email, motDePasse, telephone, cin);

            // Créer un contrat STEG par défaut pour ce nouvel abonné
            String numContrat = "CT-" + (int)(Math.random() * 900000 + 100000);
            Contrat contrat = Contrat.builder()
                    .numeroContrat(numContrat)
                    .typeAbonnement("DOMESTIQUE")
                    .district(district)
                    .adresseConsommation(adresse)
                    .numeroCompteurElectricite("ELEC-" + (int)(Math.random() * 90000 + 10000))
                    .numeroCompteurGaz("GAZ-" + (int)(Math.random() * 90000 + 10000))
                    .puissanceSouscriteKva(5)
                    .client(c)
                    .build();
            contratRepository.save(contrat);

            // Générer 2 factures démos (une payée, une en attente)
            factureService.creerFactureCalculee(contrat.getIdContrat(), "Avril - Mai 2026", 11200, 11450, 4200, 4240);
            factureService.creerFactureCalculee(contrat.getIdContrat(), "Juin - Juillet 2026", 11450, 11780, 4240, 4295);

            session.setAttribute("loggedClient", c);
            redirectAttributes.addFlashAttribute("success", "Votre compte et abonnement e-STEG ont été créés avec succès !");
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'inscription : " + e.getMessage());
            return "redirect:/?action=register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/?action=loggedout";
    }
}
