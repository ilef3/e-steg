package tn.steg.esteg.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.steg.esteg.domain.Facture;
import tn.steg.esteg.domain.StatutFacture;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {
    List<Facture> findByContrat_IdContratOrderByDateEmissionDesc(Long idContrat);
    List<Facture> findByContrat_Client_IdClientOrderByDateEmissionDesc(Long idClient);
    Optional<Facture> findByNumeroFacture(String numeroFacture);

    @Query("SELECT f FROM Facture f WHERE f.contrat.client.idClient = :clientId " +
           "AND (:statut IS NULL OR f.statut = :statut) " +
           "AND (:keyword IS NULL OR LOWER(f.numeroFacture) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(f.periodeFacturee) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(f.contrat.numeroContrat) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Facture> searchFactures(@Param("clientId") Long clientId,
                                @Param("statut") StatutFacture statut,
                                @Param("keyword") String keyword);
}
