package com.fastcleaning.controller;

import com.fastcleaning.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "*")
public class ExportController {

    @Autowired
    private ExportService exportService;

    /**
     * Exporter les collectes en PDF
     */
    @GetMapping("/collectes/pdf")
    public ResponseEntity<byte[]> exportCollectesPDF(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        byte[] pdfContent = exportService.generateCollectesPDF(dateDebut, dateFin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", 
            "collectes_" + dateDebut.toLocalDate() + "_" + dateFin.toLocalDate() + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfContent);
    }

    /**
     * Exporter les collectes en Excel
     */
    @GetMapping("/collectes/excel")
    public ResponseEntity<byte[]> exportCollectesExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        byte[] excelContent = exportService.generateCollectesExcel(dateDebut, dateFin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", 
            "collectes_" + dateDebut.toLocalDate() + "_" + dateFin.toLocalDate() + ".xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelContent);
    }

    /**
     * Exporter les tournées en PDF
     */
    @GetMapping("/tournees/pdf")
    public ResponseEntity<byte[]> exportTourneesPDF(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        byte[] pdfContent = exportService.generateTourneesPDF(dateDebut, dateFin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", 
            "tournees_" + dateDebut.toLocalDate() + "_" + dateFin.toLocalDate() + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfContent);
    }

    /**
     * Exporter les tournées en Excel
     */
    @GetMapping("/tournees/excel")
    public ResponseEntity<byte[]> exportTourneesExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        byte[] excelContent = exportService.generateTourneesExcel(dateDebut, dateFin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", 
            "tournees_" + dateDebut.toLocalDate() + "_" + dateFin.toLocalDate() + ".xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelContent);
    }

    /**
     * Exporter les points de collecte en PDF
     */
    @GetMapping("/points-collecte/pdf")
    public ResponseEntity<byte[]> exportPointsCollectePDF() {
        byte[] pdfContent = exportService.generatePointsCollectePDF();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "points_collecte.pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfContent);
    }

    /**
     * Exporter les points de collecte en Excel
     */
    @GetMapping("/points-collecte/excel")
    public ResponseEntity<byte[]> exportPointsCollecteExcel() {
        byte[] excelContent = exportService.generatePointsCollecteExcel();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "points_collecte.xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelContent);
    }

    /**
     * Exporter un rapport complet en PDF
     */
    @GetMapping("/rapport-complet/pdf")
    public ResponseEntity<byte[]> exportRapportCompletPDF(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin) {
        
        // TODO: Implémenter un rapport complet avec toutes les données
        byte[] pdfContent = exportService.generateCollectesPDF(dateDebut, dateFin);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", 
            "rapport_complet_" + dateDebut.toLocalDate() + "_" + dateFin.toLocalDate() + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfContent);
    }
} 