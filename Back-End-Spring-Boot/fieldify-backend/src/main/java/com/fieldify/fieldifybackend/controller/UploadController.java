package com.fieldify.fieldifybackend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST pour l'upload d'images de terrains.
 * Utilise des chemins absolus pour éviter les problèmes de résolution de chemin par Tomcat.
 */
@RestController
@RequestMapping("/api/upload")
@CrossOrigin(origins = "*")
@Slf4j
public class UploadController {

    /**
     * Upload multiple images et retourne les URLs relatives.
     * Les fichiers sont sauvegardés dans uploads/terrains/ à la racine du projet (chemin absolu).
     *
     * @param files les fichiers images à uploader
     * @return la liste des URLs relatives des images sauvegardées
     */
    @PostMapping
    public ResponseEntity<List<String>> upload(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest().body(List.of());
        }

        // Résoudre le dossier cible en chemin absolu à la racine du projet
        Path uploadDir = Paths.get("uploads", "terrains").toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            log.error("Impossible de créer le dossier d'upload : {}", uploadDir, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }

        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                continue;
            }

            // Générer un nom unique avec l'extension originale
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            try {
                // Utiliser Files.copy au lieu de transferTo pour éviter FileNotFoundException
                Files.copy(file.getInputStream(), uploadDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
                String url = "/uploads/terrains/" + filename;
                urls.add(url);
                log.info("Image sauvegardée : {} (chemin absolu : {})", url, uploadDir.resolve(filename));
            } catch (IOException e) {
                log.error("Erreur lors de la sauvegarde de l'image : {}", originalFilename, e);
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(urls);
    }
}
