package tn.steg.esteg.service;

import org.springframework.stereotype.Service;
import tn.steg.esteg.domain.Client;
import tn.steg.esteg.repository.ClientRepository;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Optional<Client> authentifier(String email, String motDePasse) {
        return clientRepository.findByEmail(email)
                .filter(c -> c.getMotDePasse().equals(motDePasse));
    }

    public Client inscrire(String nom, String prenom, String email, String motDePasse, String telephone, String cin) {
        if (clientRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Un compte avec cet email existe déjà.");
        }
        Client c = Client.builder()
                .nom(nom)
                .prenom(prenom)
                .email(email)
                .motDePasse(motDePasse)
                .telephone(telephone)
                .cin(cin)
                .role("CLIENT")
                .dateInscription(LocalDate.now())
                .build();
        return clientRepository.save(c);
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable: " + id));
    }
}
