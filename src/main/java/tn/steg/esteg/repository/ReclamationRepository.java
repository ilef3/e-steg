package tn.steg.esteg.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.steg.esteg.domain.Reclamation;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    List<Reclamation> findByClient_IdClientOrderByDateCreationDesc(Long idClient);
    Optional<Reclamation> findByNumeroReclamation(String numeroReclamation);
}
