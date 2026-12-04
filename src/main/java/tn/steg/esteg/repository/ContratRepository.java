package tn.steg.esteg.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.steg.esteg.domain.Contrat;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByClient_IdClient(Long idClient);
    Optional<Contrat> findByNumeroContrat(String numeroContrat);
}
