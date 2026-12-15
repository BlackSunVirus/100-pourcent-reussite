package com.reussite.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

@Service
public class ArticleFileStorageService {

    private final Path dossier;

    public ArticleFileStorageService(@Value("${app.upload-dir:${user.home}/.100-pourcent-reussite-desktop/uploads}") String dossier) {
        this.dossier = Path.of(dossier).toAbsolutePath().normalize();
    }

    public String stocker(MultipartFile fichier, boolean couverture) {
        if (fichier == null || fichier.isEmpty()) return null;
        String nomOriginal = nomOriginal(fichier);
        String extension = extension(nomOriginal);
        if (couverture) verifierImage(fichier, extension);
        String nomStocke = UUID.randomUUID() + extension;
        Path destination = resoudre(nomStocke);
        try {
            Files.createDirectories(dossier);
            fichier.transferTo(destination);
            return nomStocke;
        } catch (IOException e) {
            try {
                Files.deleteIfExists(destination);
            } catch (IOException ignored) {
            }
            throw new IllegalStateException("Impossible d’enregistrer le fichier.", e);
        }
    }

    public void supprimer(String nomStocke) {
        if (nomStocke == null || nomStocke.isBlank()) return;
        try {
            Files.deleteIfExists(resoudre(nomStocke));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de supprimer le fichier.", e);
        }
    }

    public Path dossier() {
        return dossier;
    }

    private Path resoudre(String nomStocke) {
        Path fichier = dossier.resolve(nomStocke).normalize();
        if (!fichier.startsWith(dossier)) throw new IllegalArgumentException("Nom de fichier invalide.");
        return fichier;
    }

    private static void verifierImage(MultipartFile fichier, String extension) {
        if (!extension.matches("\\.(png|jpe?g)")) {
            throw new IllegalArgumentException("La couverture doit être une image JPG ou PNG.");
        }
        try (var flux = fichier.getInputStream()) {
            if (ImageIO.read(flux) == null) {
                throw new IllegalArgumentException("Le fichier de couverture n’est pas une image valide.");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Impossible de lire l’image de couverture.", e);
        }
    }

    public static String nomOriginal(MultipartFile fichier) {
        String nom = StringUtils.cleanPath(fichier.getOriginalFilename() == null ? "" : fichier.getOriginalFilename())
                .replace('\\', '/');
        nom = nom.substring(nom.lastIndexOf('/') + 1).replaceAll("[\\p{Cntrl}]", "").strip();
        if (nom.isBlank() || nom.equals(".") || nom.equals("..")) nom = "fichier";
        return nom.length() <= 255 ? nom : nom.substring(nom.length() - 255);
    }

    private static String extension(String nom) {
        int point = nom.lastIndexOf('.');
        if (point < 0 || point == nom.length() - 1) return "";
        String extension = nom.substring(point + 1).toLowerCase(Locale.ROOT);
        return extension.matches("[a-z0-9]{1,10}") ? "." + extension : "";
    }
}