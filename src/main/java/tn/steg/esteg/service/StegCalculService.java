package tn.steg.esteg.service;

import lombok.Builder;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class StegCalculService {

    @Getter
    @Builder
    public static class ResultatCalculSteg {
        private long consommationElecKwh;
        private BigDecimal montantElecHT;
        private long consommationGazM3;
        private BigDecimal montantGazHT;
        private BigDecimal redevancesFixesHT;
        private BigDecimal montantTVA;
        private BigDecimal contributionRtt;
        private BigDecimal timbreFiscal;
        private BigDecimal totalTTC;
    }

    /**
     * Algorithme officiel de calcul de consommation et tarification par tranches STEG
     */
    public ResultatCalculSteg calculerFacture(long indexAncienElec, long indexNouveauElec,
                                            long indexAncienGaz, long indexNouveauGaz) {

        long consoElec = Math.max(0, indexNouveauElec - indexAncienElec);
        long consoGaz = Math.max(0, indexNouveauGaz - indexAncienGaz);

        // 1. Calcul Électricité par tranches progressives
        BigDecimal montantElec = BigDecimal.ZERO;
        long resteElec = consoElec;

        if (resteElec > 0) {
            long t1 = Math.min(resteElec, 50);
            montantElec = montantElec.add(BigDecimal.valueOf(t1).multiply(new BigDecimal("0.075")));
            resteElec -= t1;
        }
        if (resteElec > 0) {
            long t2 = Math.min(resteElec, 50);
            montantElec = montantElec.add(BigDecimal.valueOf(t2).multiply(new BigDecimal("0.108")));
            resteElec -= t2;
        }
        if (resteElec > 0) {
            long t3 = Math.min(resteElec, 100);
            montantElec = montantElec.add(BigDecimal.valueOf(t3).multiply(new BigDecimal("0.176")));
            resteElec -= t3;
        }
        if (resteElec > 0) {
            long t4 = Math.min(resteElec, 100);
            montantElec = montantElec.add(BigDecimal.valueOf(t4).multiply(new BigDecimal("0.218")));
            resteElec -= t4;
        }
        if (resteElec > 0) {
            montantElec = montantElec.add(BigDecimal.valueOf(resteElec).multiply(new BigDecimal("0.350")));
        }

        // 2. Calcul Gaz par tranches
        BigDecimal montantGaz = BigDecimal.ZERO;
        long resteGaz = consoGaz;

        if (resteGaz > 0) {
            long g1 = Math.min(resteGaz, 30);
            montantGaz = montantGaz.add(BigDecimal.valueOf(g1).multiply(new BigDecimal("0.231")));
            resteGaz -= g1;
        }
        if (resteGaz > 0) {
            long g2 = Math.min(resteGaz, 30);
            montantGaz = montantGaz.add(BigDecimal.valueOf(g2).multiply(new BigDecimal("0.341")));
            resteGaz -= g2;
        }
        if (resteGaz > 0) {
            montantGaz = montantGaz.add(BigDecimal.valueOf(resteGaz).multiply(new BigDecimal("0.495")));
        }

        // 3. Redevances Fixes (Compteurs et abonnement)
        BigDecimal redevanceElec = new BigDecimal("4.200");
        BigDecimal redevanceGaz = new BigDecimal("2.300");
        BigDecimal redevancesFixes = redevanceElec.add(redevanceGaz);

        // 4. Taxes & TVA
        // 7% sur consommation énergie + 19% sur redevances
        BigDecimal tvaEnergie = montantElec.add(montantGaz).multiply(new BigDecimal("0.07"));
        BigDecimal tvaRedevances = redevancesFixes.multiply(new BigDecimal("0.19"));
        BigDecimal tvaTotal = tvaEnergie.add(tvaRedevances).setScale(3, RoundingMode.HALF_UP);

        BigDecimal rtt = new BigDecimal("2.500"); // Redevance Télévision Tunisienne
        BigDecimal timbre = new BigDecimal("1.000"); // Timbre fiscal d'État

        BigDecimal totalHT = montantElec.add(montantGaz).add(redevancesFixes);
        BigDecimal totalTTC = totalHT.add(tvaTotal).add(rtt).add(timbre).setScale(3, RoundingMode.HALF_UP);

        return ResultatCalculSteg.builder()
                .consommationElecKwh(consoElec)
                .montantElecHT(montantElec.setScale(3, RoundingMode.HALF_UP))
                .consommationGazM3(consoGaz)
                .montantGazHT(montantGaz.setScale(3, RoundingMode.HALF_UP))
                .redevancesFixesHT(redevancesFixes.setScale(3, RoundingMode.HALF_UP))
                .montantTVA(tvaTotal)
                .contributionRtt(rtt.setScale(3, RoundingMode.HALF_UP))
                .timbreFiscal(timbre.setScale(3, RoundingMode.HALF_UP))
                .totalTTC(totalTTC)
                .build();
    }
}
