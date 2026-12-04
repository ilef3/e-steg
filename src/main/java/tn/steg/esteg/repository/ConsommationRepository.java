package tn.steg.esteg.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.steg.esteg.domain.Consommation;

import java.util.List;

@Repository
public interface ConsommationRepository extends JpaRepository<Consommation, Long> {
    List<Consommation> findByContrat_IdContratOrderByAnneeAsc(Long idContrat);
    List<Consommation> findByContrat_Client_IdClientOrderByAnneeAsc(Long idClient);
}
