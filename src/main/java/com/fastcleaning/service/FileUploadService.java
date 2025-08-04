package com.fastcleaning.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-size:10485760}") // 10MB par défaut
    private long maxFileSize;

    @Value("${app.upload.allowed-types:image/jpeg,image/png,image/gif}")
    private String allowedTypes;

    public String uploadImage(MultipartFile file, String subDirectory) throws IOException {
        // Validation du fichier
        validateFile(file);

        // Créer le répertoire s'il n'existe pas
        Path uploadPath = Paths.get(uploadDir, subDirectory);
        Files.createDirectories(uploadPath);

        // Générer un nom de fichier unique
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

        // Sauvegarder le fichier
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Retourner le chemin relatif
        return subDirectory + "/" + uniqueFilename;
    }

    public void deleteImage(String filePath) throws IOException {
        Path fullPath = Paths.get(uploadDir, filePath);
        if (Files.exists(fullPath)) {
            Files.delete(fullPath);
        }
    }

    public byte[] getImage(String filePath) throws IOException {
        Path fullPath = Paths.get(uploadDir, filePath);
        if (Files.exists(fullPath)) {
            return Files.readAllBytes(fullPath);
        }
        throw new IOException("File not found: " + filePath);
    }

    private void validateFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new IOException("File size exceeds maximum allowed size: " + maxFileSize + " bytes");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new IOException("File type not allowed. Allowed types: " + allowedTypes);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    public String getUploadDir() {
        return uploadDir;
    }

    public long getMaxFileSize() {
        return maxFileSize;
    }

    public String getAllowedTypes() {
        return allowedTypes;
    }
} 