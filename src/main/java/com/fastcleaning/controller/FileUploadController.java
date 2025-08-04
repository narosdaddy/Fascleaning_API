package com.fastcleaning.controller;

import com.fastcleaning.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload/collecte")
    @PreAuthorize("hasRole('AGENT')")
    public ResponseEntity<Map<String, String>> uploadCollecteImage(@RequestParam("file") MultipartFile file) {
        try {
            String filePath = fileUploadService.uploadImage(file, "collectes");
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Image uploaded successfully");
            response.put("filePath", filePath);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/upload/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLIENT')")
    public ResponseEntity<Map<String, String>> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        try {
            String filePath = fileUploadService.uploadImage(file, "profiles");
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Profile image uploaded successfully");
            response.put("filePath", filePath);
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/image/{subDirectory}/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String subDirectory, @PathVariable String filename) {
        try {
            String filePath = subDirectory + "/" + filename;
            byte[] imageBytes = fileUploadService.getImage(filePath);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG);
            headers.setContentLength(imageBytes.length);
            
            return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/image/{subDirectory}/{filename}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
    public ResponseEntity<Map<String, String>> deleteImage(@PathVariable String subDirectory, @PathVariable String filename) {
        try {
            String filePath = subDirectory + "/" + filename;
            fileUploadService.deleteImage(filePath);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Image deleted successfully");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getUploadConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("maxFileSize", fileUploadService.getMaxFileSize());
        config.put("allowedTypes", fileUploadService.getAllowedTypes());
        config.put("uploadDir", fileUploadService.getUploadDir());
        
        return ResponseEntity.ok(config);
    }
} 