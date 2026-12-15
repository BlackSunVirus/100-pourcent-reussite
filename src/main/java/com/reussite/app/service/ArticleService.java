package com.reussite.app.service;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.model.PieceJointe;
import com.reussite.app.model.StatutArticle;
import com.reussite.app.model.Tag;
import com.reussite.app.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ArticleService {

    private static final long TAILLE_COUVERTURE_MAX = 5L * 1024 * 1024;
    private static final long TAILLE_PIECE_MAX = 20L * 1024 * 1024;

    private final ArticleRepository articles;
    private final TagService tagService;
    private final ArticleContentSanitizer sanitizer;
    private final ArticleFileStorageService stockage;

    public ArticleService(ArticleRepository articles, TagService tagService,
                          ArticleContentSanitizer sanitizer, ArticleFileStorageService stockage) {
        this.articles = articles;
        this.tagService = tagService;
        this.sanitizer = sanitizer;
        this.stockage = stockage;
    }

    @Transactional(readOnly = true)
    public List<Article> tous(String tag) {
        return tag == null || tag.isBlank()
                ? articles.findAllByOrderByDateCreationDescIdDesc()
                : articles.findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(tag.strip());
    }

    @Transactional(readOnly = true)
    public Article trouver(Long id) {
        return articles.findWithPiecesJointesById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article introuvable."));
    }

    @Transactional
    public Article enregistrer(ArticleForm form, StatutArticle statut) {
        verifier(form, statut);
        Set<Tag> tags = tagService.resoudre(form.getTags());
        Article article = form.getId() == null
                ? new Article(form.getTitre().strip())
                : trouver(form.getId());
        String ancienneCouverture = article.getPhoto();
        List<String> fichiersASupprimer = new ArrayList<>();
        List<String> nouveauxFichiers = new ArrayList<>();

        try {
            article.setTitre(form.getTitre().strip());
            article.setDescriptionCourte(viderSiBlanc(form.getDescription()));
            article.setDescription(sanitizer.nettoyer(form.getContenu()));
            article.setStatut(statut);
            for (Tag tag : new ArrayList<>(article.getTags())) article.retirerTag(tag);
            tags.forEach(article::ajouterTag);

            MultipartFile couverture = form.getCouverture();
            if (form.isSupprimerCouverture() || (couverture != null && !couverture.isEmpty())) {
                article.setPhoto(null);
                ajouterSuppression(fichiersASupprimer, ancienneCouverture);
            }
            if (couverture != null && !couverture.isEmpty()) {
                verifierTaille(couverture, TAILLE_COUVERTURE_MAX, "La couverture ne peut pas dépasser 5 Mo.");
                String fichier = stockage.stocker(couverture, true);
                nouveauxFichiers.add(fichier);
                article.setPhoto(fichier);
            }

            for (Long idPiece : form.getPiecesASupprimer()) {
                article.getPiecesJointes().stream().filter(piece -> piece.getId().equals(idPiece)).findFirst()
                        .ifPresent(piece -> {
                            article.retirerPieceJointe(piece);
                            ajouterSuppression(fichiersASupprimer, piece.getCheminFichier());
                        });
            }
            for (MultipartFile fichier : form.getPiecesJointes()) {
                if (fichier == null || fichier.isEmpty()) continue;
                verifierTaille(fichier, TAILLE_PIECE_MAX, "Une pièce jointe ne peut pas dépasser 20 Mo.");
                String chemin = stockage.stocker(fichier, false);
                nouveauxFichiers.add(chemin);
                PieceJointe piece = new PieceJointe(ArticleFileStorageService.nomOriginal(fichier), chemin,
                        typeContenu(fichier), fichier.getSize());
                article.ajouterPieceJointe(piece);
            }

            Article sauvegarde = articles.save(article);
            supprimerApresCommit(fichiersASupprimer);
            return sauvegarde;
        } catch (RuntimeException e) {
            nouveauxFichiers.forEach(stockage::supprimer);
            throw e;
        }
    }

    @Transactional
    public void supprimer(Long id) {
        Article article = trouver(id);
        List<String> fichiers = new ArrayList<>();
        ajouterSuppression(fichiers, article.getPhoto());
        article.getPiecesJointes().forEach(piece -> ajouterSuppression(fichiers, piece.getCheminFichier()));
        articles.delete(article);
        supprimerApresCommit(fichiers);
    }

    public static String tailleLisible(long octets) {
        if (octets >= 1024L * 1024) return String.format("%.1f Mo", octets / (1024d * 1024));
        return Math.max(1, Math.round(octets / 1024d)) + " Ko";
    }

    private void verifier(ArticleForm form, StatutArticle statut) {
        if (form.getTitre() == null || form.getTitre().isBlank()) throw new IllegalArgumentException("Le titre est obligatoire.");
        if (form.getTitre().strip().length() > 120) throw new IllegalArgumentException("Le titre ne peut pas dépasser 120 caractères.");
        if (form.getDescription() != null && form.getDescription().length() > 200) {
            throw new IllegalArgumentException("La description courte ne peut pas dépasser 200 caractères.");
        }
        if (statut == StatutArticle.PUBLIE && sanitizer.estVide(form.getContenu())) {
            throw new IllegalArgumentException("Le contenu est obligatoire pour publier l’article.");
        }
        tagService.verifier(form.getTags()).ifPresent(message -> { throw new IllegalArgumentException(message); });
    }

    private static void verifierTaille(MultipartFile fichier, long max, String message) {
        if (fichier.getSize() > max) throw new IllegalArgumentException(message);
    }

    private static String viderSiBlanc(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.strip();
    }

    private static String typeContenu(MultipartFile fichier) {
        return fichier.getContentType() == null || fichier.getContentType().isBlank()
                ? "application/octet-stream" : fichier.getContentType();
    }

    private static void ajouterSuppression(List<String> fichiers, String chemin) {
        if (chemin != null && !chemin.isBlank()) fichiers.add(chemin);
    }

    private void supprimerApresCommit(List<String> fichiers) {
        if (fichiers.isEmpty()) return;
        List<String> copies = List.copyOf(fichiers);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                copies.forEach(stockage::supprimer);
            }
        });
    }
}