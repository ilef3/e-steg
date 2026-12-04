package tn.steg.esteg.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import tn.steg.esteg.domain.Facture;
import tn.steg.esteg.domain.StatutFacture;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfFactureService {

    public byte[] genererFacturePdf(Facture f) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(13, 71, 161));
            Font fontSousTitre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(55, 71, 79));
            Font fontGras = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font fontBlanc = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font fontGrandTTC = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(13, 71, 161));

            // En-tête officiel STEG
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{60, 40});

            PdfPCell c1 = new PdfPCell();
            c1.setBorder(Rectangle.NO_BORDER);
            c1.addElement(new Paragraph("SOCIÉTÉ TUNISIENNE DE L'ÉLECTRICITÉ ET DU GAZ", fontTitre));
            c1.addElement(new Paragraph("Espace Client e-STEG • " + f.getContrat().getDistrict(), fontSousTitre));
            c1.addElement(new Paragraph("Portail National de Paiement & Facturation", fontNormal));
            headerTable.addCell(c1);

            PdfPCell c2 = new PdfPCell();
            c2.setBorder(Rectangle.BOX);
            c2.setBackgroundColor(new Color(237, 242, 247));
            c2.setPadding(8);
            c2.addElement(new Paragraph("FACTURE N°: " + f.getNumeroFacture(), fontGras));
            c2.addElement(new Paragraph("Date d'émission: " + f.getDateEmission().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), fontNormal));
            c2.addElement(new Paragraph("Date limite: " + f.getDateEcheance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), fontNormal));
            String statutLabel = f.getStatut() == StatutFacture.PAYEE ? "STATUT: PAYÉE LE " + f.getDatePaiement() : "STATUT: EN ATTENTE DE RÈGLEMENT";
            Paragraph pStatut = new Paragraph(statutLabel, fontGras);
            pStatut.getFont().setColor(f.getStatut() == StatutFacture.PAYEE ? new Color(46, 125, 50) : new Color(198, 40, 40));
            c2.addElement(pStatut);
            headerTable.addCell(c2);

            document.add(headerTable);
            document.add(new Paragraph(" "));

            // Informations Client & Contrat
            PdfPTable clientTable = new PdfPTable(2);
            clientTable.setWidthPercentage(100);
            clientTable.setWidths(new float[]{50, 50});

            PdfPCell cellClient = new PdfPCell();
            cellClient.setBackgroundColor(new Color(248, 250, 252));
            cellClient.setPadding(8);
            cellClient.addElement(new Paragraph("TITULAIRE DU COMPTE", fontSousTitre));
            cellClient.addElement(new Paragraph("Nom: " + f.getContrat().getClient().getPrenom() + " " + f.getContrat().getClient().getNom(), fontNormal));
            cellClient.addElement(new Paragraph("CIN: " + f.getContrat().getClient().getCin(), fontNormal));
            cellClient.addElement(new Paragraph("Email: " + f.getContrat().getClient().getEmail(), fontNormal));
            cellClient.addElement(new Paragraph("Téléphone: " + f.getContrat().getClient().getTelephone(), fontNormal));
            clientTable.addCell(cellClient);

            PdfPCell cellContrat = new PdfPCell();
            cellContrat.setBackgroundColor(new Color(248, 250, 252));
            cellContrat.setPadding(8);
            cellContrat.addElement(new Paragraph("DONNÉES D'ABONNEMENT", fontSousTitre));
            cellContrat.addElement(new Paragraph("Contrat N°: " + f.getContrat().getNumeroContrat(), fontNormal));
            cellContrat.addElement(new Paragraph("Adresse: " + f.getContrat().getAdresseConsommation(), fontNormal));
            cellContrat.addElement(new Paragraph("Compteur Élec: " + f.getContrat().getNumeroCompteurElectricite() + " | Gaz: " + f.getContrat().getNumeroCompteurGaz(), fontNormal));
            cellContrat.addElement(new Paragraph("Période: " + f.getPeriodeFacturee(), fontNormal));
            clientTable.addCell(cellContrat);

            document.add(clientTable);
            document.add(new Paragraph(" "));

            // Tableau des relevés et consommations
            PdfPTable detailTable = new PdfPTable(5);
            detailTable.setWidthPercentage(100);
            detailTable.setWidths(new float[]{30, 18, 18, 17, 17});

            String[] entetes = {"Énergie", "Ancien Index", "Nouvel Index", "Quantité", "Montant HT (DT)"};
            for (String h : entetes) {
                PdfPCell th = new PdfPCell(new Phrase(h, fontBlanc));
                th.setBackgroundColor(new Color(13, 71, 161));
                th.setPadding(6);
                th.setHorizontalAlignment(Element.ALIGN_CENTER);
                detailTable.addCell(th);
            }

            // Ligne Électricité
            detailTable.addCell(new Phrase("Électricité Basse Tension", fontNormal));
            detailTable.addCell(new Phrase(String.valueOf(f.getIndexAncienElec()), fontNormal));
            detailTable.addCell(new Phrase(String.valueOf(f.getIndexNouveauElec()), fontNormal));
            detailTable.addCell(new Phrase(f.getConsommationElecKwh() + " kWh", fontNormal));
            detailTable.addCell(new Phrase(f.getMontantElecHT() + " DT", fontNormal));

            // Ligne Gaz
            detailTable.addCell(new Phrase("Gaz Naturel Basse Pression", fontNormal));
            detailTable.addCell(new Phrase(String.valueOf(f.getIndexAncienGaz()), fontNormal));
            detailTable.addCell(new Phrase(String.valueOf(f.getIndexNouveauGaz()), fontNormal));
            detailTable.addCell(new Phrase(f.getConsommationGazM3() + " m³", fontNormal));
            detailTable.addCell(new Phrase(f.getMontantGazHT() + " DT", fontNormal));

            document.add(detailTable);
            document.add(new Paragraph(" "));

            // Décompte financier complet
            PdfPTable decompteTable = new PdfPTable(2);
            decompteTable.setWidthPercentage(60);
            decompteTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            decompteTable.setWidths(new float[]{65, 35});

            ajouterLigneDecompte(decompteTable, "Total Énergie HT :", f.getMontantElecHT().add(f.getMontantGazHT()) + " DT", fontNormal);
            ajouterLigneDecompte(decompteTable, "Redevances Fixes d'Abonnement HT :", f.getRedevancesHT() + " DT", fontNormal);
            ajouterLigneDecompte(decompteTable, "TVA (7% & 19%) :", f.getMontantTVA() + " DT", fontNormal);
            ajouterLigneDecompte(decompteTable, "Redevance RTT (Télévision) :", f.getContributionRtt() + " DT", fontNormal);
            ajouterLigneDecompte(decompteTable, "Droit de Timbre Fiscal :", f.getTimbreFiscal() + " DT", fontNormal);

            PdfPCell cellTotalLabel = new PdfPCell(new Phrase("MONTANT TOTAL À PAYER (TTC) :", fontGrandTTC));
            cellTotalLabel.setBackgroundColor(new Color(227, 242, 253));
            cellTotalLabel.setPadding(8);
            decompteTable.addCell(cellTotalLabel);

            PdfPCell cellTotalVal = new PdfPCell(new Phrase(f.getMontantTotalTTC() + " DT", fontGrandTTC));
            cellTotalVal.setBackgroundColor(new Color(227, 242, 253));
            cellTotalVal.setPadding(8);
            cellTotalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            decompteTable.addCell(cellTotalVal);

            document.add(decompteTable);
            document.add(new Paragraph(" "));

            // Pied de page
            Paragraph footer = new Paragraph("Société Tunisienne de l'Électricité et du Gaz (STEG) • Espace Client en ligne e-STEG\nPour toute assistance, contactez le centre de relation client au 71 341 311 ou déposez une réclamation en ligne.", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    private void ajouterLigneDecompte(PdfPTable table, String label, String valeur, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        c1.setBorder(Rectangle.BOTTOM);
        c1.setPadding(4);
        table.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase(valeur, font));
        c2.setBorder(Rectangle.BOTTOM);
        c2.setPadding(4);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(c2);
    }
}
