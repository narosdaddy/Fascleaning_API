package com.fastcleaning.service;

import com.fastcleaning.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExportService {

    @Autowired
    private CollecteService collecteService;
    
    @Autowired
    private TourneeService tourneeService;
    
    @Autowired
    private PointCollecteService pointCollecteService;
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private ReclamationService reclamationService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Générer un rapport PDF des collectes (placeholder)
     */
    public byte[] generateCollectesPDF(LocalDateTime dateDebut, LocalDateTime dateFin) {
        // TODO: Implémenter avec iText7 quand les dépendances seront correctement configurées
        String placeholder = "Rapport PDF des collectes - " + dateDebut.format(DATE_ONLY_FORMATTER) + " à " + dateFin.format(DATE_ONLY_FORMATTER);
        return placeholder.getBytes();
    }

    /**
     * Générer un rapport PDF des tournées (placeholder)
     */
    public byte[] generateTourneesPDF(LocalDateTime dateDebut, LocalDateTime dateFin) {
        // TODO: Implémenter avec iText7 quand les dépendances seront correctement configurées
        String placeholder = "Rapport PDF des tournées - " + dateDebut.format(DATE_ONLY_FORMATTER) + " à " + dateFin.format(DATE_ONLY_FORMATTER);
        return placeholder.getBytes();
    }

    /**
     * Générer un rapport PDF des points de collecte (placeholder)
     */
    public byte[] generatePointsCollectePDF() {
        // TODO: Implémenter avec iText7 quand les dépendances seront correctement configurées
        String placeholder = "Rapport PDF des points de collecte";
        return placeholder.getBytes();
    }

    /**
     * Générer un rapport Excel des collectes
     */
    public byte[] generateCollectesExcel(LocalDateTime dateDebut, LocalDateTime dateFin) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Collectes");

            // Style pour l'en-tête
            CellStyle headerStyle = createHeaderStyle(workbook);

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Point de Collecte", "Agent", "Date", "Quantité", "Statut", "Niveau Avant", "Niveau Après"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            List<Collecte> collectes = collecteService.getAllCollectes();
            int rowNum = 1;
            for (Collecte collecte : collectes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(collecte.getId());
                row.createCell(1).setCellValue(collecte.getPointCollecte() != null ? collecte.getPointCollecte().getNom() : "");
                row.createCell(2).setCellValue(collecte.getAgent() != null ? 
                    collecte.getAgent().getPrenom() + " " + collecte.getAgent().getNom() : "");
                row.createCell(3).setCellValue(collecte.getDateCollecte() != null ? 
                    collecte.getDateCollecte().format(DATE_FORMATTER) : "");
                row.createCell(4).setCellValue(collecte.getQuantiteCollectee() != null ? collecte.getQuantiteCollectee() : 0);
                row.createCell(5).setCellValue(collecte.getStatut() != null ? collecte.getStatut().name() : "");
                row.createCell(6).setCellValue(collecte.getNiveauAvantCollecte() != null ? collecte.getNiveauAvantCollecte() : 0);
                row.createCell(7).setCellValue(collecte.getNiveauApresCollecte() != null ? collecte.getNiveauApresCollecte() : 0);
            }

            // Auto-dimensionner les colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du Excel", e);
        }
    }

    /**
     * Générer un rapport Excel des tournées
     */
    public byte[] generateTourneesExcel(LocalDateTime dateDebut, LocalDateTime dateFin) {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Tournées");

            // Style pour l'en-tête
            CellStyle headerStyle = createHeaderStyle(workbook);

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Nom", "Agent", "Date Planifiée", "Statut", "Points de Collecte"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            List<Tournee> tournees = tourneeService.getAllTournees();
            int rowNum = 1;
            for (Tournee tournee : tournees) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(tournee.getId());
                row.createCell(1).setCellValue(tournee.getNom());
                row.createCell(2).setCellValue(tournee.getAgent() != null ? 
                    tournee.getAgent().getPrenom() + " " + tournee.getAgent().getNom() : "");
                row.createCell(3).setCellValue(tournee.getDatePlanification() != null ? 
                    tournee.getDatePlanification().format(DATE_FORMATTER) : "");
                row.createCell(4).setCellValue(tournee.getStatut() != null ? tournee.getStatut().name() : "");
                row.createCell(5).setCellValue(tournee.getPointsCollecte() != null ? tournee.getPointsCollecte().size() : 0);
            }

            // Auto-dimensionner les colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du Excel", e);
        }
    }

    /**
     * Générer un rapport Excel des points de collecte
     */
    public byte[] generatePointsCollecteExcel() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Points de Collecte");

            // Style pour l'en-tête
            CellStyle headerStyle = createHeaderStyle(workbook);

            // En-tête
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Nom", "Adresse", "Type", "Niveau", "Statut", "Capacité Max"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Données
            List<PointCollecte> points = pointCollecteService.getAllPointsCollecte();
            int rowNum = 1;
            for (PointCollecte point : points) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(point.getId());
                row.createCell(1).setCellValue(point.getNom());
                row.createCell(2).setCellValue(point.getAdresse());
                row.createCell(3).setCellValue(point.getTypeDechet() != null ? point.getTypeDechet().name() : "");
                row.createCell(4).setCellValue(point.getNiveauRemplissage() != null ? point.getNiveauRemplissage() : 0);
                row.createCell(5).setCellValue(point.isActif() ? "Actif" : "Inactif");
                row.createCell(6).setCellValue(point.getCapaciteMax() != null ? point.getCapaciteMax() : 0);
            }

            // Auto-dimensionner les colonnes
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du Excel", e);
        }
    }

    // Méthodes utilitaires pour les statistiques

    private Map<String, Object> getCollectesStats(LocalDateTime dateDebut, LocalDateTime dateFin) {
        Map<String, Object> stats = new HashMap<>();
        List<Collecte> collectes = collecteService.getAllCollectes();
        
        stats.put("Total collectes", collectes.size());
        stats.put("Collectes terminées", collectes.stream()
            .filter(c -> c.getStatut() != null && c.getStatut().name().equals("TERMINEE"))
            .count());
        stats.put("Collectes en cours", collectes.stream()
            .filter(c -> c.getStatut() != null && c.getStatut().name().equals("EN_COURS"))
            .count());
        stats.put("Quantité totale", collectes.stream()
            .mapToDouble(c -> c.getQuantiteCollectee() != null ? c.getQuantiteCollectee() : 0)
            .sum());
        
        return stats;
    }

    private Map<String, Object> getTourneesStats(LocalDateTime dateDebut, LocalDateTime dateFin) {
        Map<String, Object> stats = new HashMap<>();
        List<Tournee> tournees = tourneeService.getAllTournees();
        
        stats.put("Total tournées", tournees.size());
        stats.put("Tournées terminées", tournees.stream()
            .filter(t -> t.getStatut() != null && t.getStatut().name().equals("TERMINEE"))
            .count());
        stats.put("Tournées en cours", tournees.stream()
            .filter(t -> t.getStatut() != null && t.getStatut().name().equals("EN_COURS"))
            .count());
        stats.put("Tournées planifiées", tournees.stream()
            .filter(t -> t.getStatut() != null && t.getStatut().name().equals("PLANIFIEE"))
            .count());
        
        return stats;
    }

    // Méthodes utilitaires pour Excel

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }
} 