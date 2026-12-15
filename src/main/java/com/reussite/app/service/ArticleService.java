package com.reussite.app.service;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.model.PieceJointe;
import com.reussite.app.model.Tag;
import com.reussite.app.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ArticleService {

    public static final int TITRE_MAX = 255;
    public static final int DESCRIPTION_COURTE_MAX = 500;
    private static final Set<String> TYPES_PHOTO = Set.of("image/jpeg", "image/png");

    private final ArticleRepository articles;
    private final TagService tagService;
    /** Dossier où sont rangés photos et pièces jointes (servi sous /uploads/**, voir UploadsConfig). */
    private final Path dossierUploads;

    public ArticleService(ArticleRepository articles, TagService tagService,
                          @Value("${app.uploads.dossier:uploads}") String dossierUploads) {
        this.articles = articles;
        this.tagService = tagService;
        this.dossierUploads = Paths.get(dossierUploads).toAbsolutePath().normalize();
    }

    // ------------------------------------------------------------------ Lecture

    @Transactional(readOnly = true)
    public List<Article> tous() {
        return articles.findAllByOrderByTitreAsc();
    }

    @Transactional(readOnly = true)
    public List<Article> parTag(String libelle) {
        return articles.findByTagsLibelleIgnoreCaseOrderByTitreAsc(libelle);
    }

    /** Formulaire pré-rempli pour modifier un article existant. */
    @Transactional(readOnly = true)
    public ArticleForm formulaire(Long id) {
        Article a = articles.findWithPiecesJointesAndTagsById(id)
                .orElseThrow(() -> new NoSuchElementException("Article introuvable : " + id));
        ArticleForm form = new ArticleForm();
        form.setId(a.getId());
        form.setTitre(a.getTitre());
        form.setDescriptionCourte(a.getDescriptionCourte());
        form.setDescription(a.getDescription());
        form.setTags(new ArrayList<>(a.getTags().stream().map(Tag::getLibelle).toList()));
        form.setPhotoActuelle(a.getPhoto());
        form.setPiecesActuelles(new ArrayList<>(a.getPiecesJointes()));
        return form;
    }

    /** Recharge photo et pièces actuelles dans le formulaire (réaffichage après une erreur). */
    @Transactional(readOnly = true)
    public void completerAffichage(ArticleForm form) {
        if (form.getId() == null) return;
        articles.findWithPiecesJointesAndTagsById(form.getId()).ifPresent(a -> {
            form.setPhotoActuelle(a.getPhoto());
            form.setPiecesActuelles(new ArrayList<>(a.getPiecesJointes()));
        });
    }

    // ------------------------------------------------------------------ Vérification

    /**
     * Erreurs de saisie, par champ (clé = nom du champ dans le template), comme SyntheseService.verifier.
     * Publier demande en plus un contenu et au moins un tag ; un brouillon n'a besoin que du titre.
     */
    public Map<String, String> verifier(ArticleForm form, boolean publier, MultipartFile photo) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String titre = nettoyer(form.getTitre());
        if (titre == null) erreurs.put("titre", "Le titre est obligatoire.");
        else if (titre.length() > TITRE_MAX) erreurs.put("titre", "Le titre fait " + TITRE_MAX + " caractères maximum.");

        String courte = nettoyer(form.getDescriptionCourte());
        if (courte != null && courte.length() > DESCRIPTION_COURTE_MAX)
            erreurs.put("descriptionCourte", "La description fait " + DESCRIPTION_COURTE_MAX + " caractères maximum.");

        if (publier && texteVide(form.getDescription()))
            erreurs.put("description", "Écris le contenu de l'article avant de le publier.");

        tagService.verifier(form.getTags()).ifPresent(e -> erreurs.put("tags", e));
        if (publier && !erreurs.containsKey("tags") && form.getTags().stream().allMatch(t -> nettoyer(t) == null))
            erreurs.put("tags", "Ajoute au moins un tag pour publier.");

        if (photo != null && !photo.isEmpty() && !TYPES_PHOTO.contains(photo.getContentType()))
            erreurs.put("photo", "La photo doit être une image JPG ou PNG.");
        return erreurs;
    }

    // ------------------------------------------------------------------ Écriture

    /**
     * Crée ou met à jour l'article, ses tags (créés s'ils n'existent pas), sa photo et ses pièces jointes.
     *
     * @param supprimerPhoto     true si l'utilisateur a cliqué « Retirer » sur la photo actuelle
     * @param nouvellesPieces    fichiers ajoutés (peut contenir des fichiers vides : ignorés)
     * @param piecesASupprimer   id des pièces jointes existantes à supprimer
     */
    @Transactional
    public Article enregistrer(ArticleForm form, MultipartFile photo, boolean supprimerPhoto,
                               List<MultipartFile> nouvellesPieces, List<Long> piecesASupprimer) {
        Article a = form.getId() == null
                ? new Article(nettoyer(form.getTitre()))
                : articles.findWithPiecesJointesAndTagsById(form.getId())
                .orElseThrow(() -> new NoSuchElementException("Article introuvable : " + form.getId()));

        a.setTitre(nettoyer(form.getTitre()));
        a.setDescriptionCourte(nettoyer(form.getDescriptionCourte()));
        a.setDescription(nettoyerHtml(form.getDescription()));
        a.remplacerTags(tagService.resoudre(form.getTags()));

        // Photo (RG7 : une au plus) : une nouvelle remplace l'ancienne
        boolean nouvellePhoto = photo != null && !photo.isEmpty();
        if ((nouvellePhoto || supprimerPhoto) && a.getPhoto() != null) {
            effacerFichier(a.getPhoto());
            a.setPhoto(null);
        }
        if (nouvellePhoto) a.setPhoto(stocker(photo));

        // Pièces jointes à supprimer (RG9 / décision 3 : le fichier sur disque aussi)
        if (piecesASupprimer != null && !piecesASupprimer.isEmpty()) {
            for (PieceJointe p : new ArrayList<>(a.getPiecesJointes())) {
                if (piecesASupprimer.contains(p.getId())) {
                    effacerFichier(p.getCheminFichier());
                    a.retirerPieceJointe(p);
                }
            }
        }

        // Nouvelles pièces jointes (RG8)
        if (nouvellesPieces != null) {
            for (MultipartFile f : nouvellesPieces) {
                if (f == null || f.isEmpty()) continue;
                String type = f.getContentType() == null ? "application/octet-stream" : f.getContentType();
                a.ajouterPieceJointe(new PieceJointe(nomOriginal(f), stocker(f), type, f.getSize()));
            }
        }
        return articles.save(a);
    }

    /** RG9 + décision 3 : supprime l'article, ses pièces jointes en base (cascade) et tous ses fichiers. */
    @Transactional
    public void supprimer(Long id) {
        articles.findWithPiecesJointesById(id).ifPresent(a -> {
            a.getPiecesJointes().forEach(p -> effacerFichier(p.getCheminFichier()));
            if (a.getPhoto() != null) effacerFichier(a.getPhoto());
            articles.delete(a);
        });
    }

    // ------------------------------------------------------------------ Fichiers

    /** Enregistre le fichier sous un nom unique et renvoie ce nom (stocké en base). */
    private String stocker(MultipartFile fichier) {
        String extension = StringUtils.getFilenameExtension(nomOriginal(fichier));
        String nom = UUID.randomUUID() + (extension == null ? "" : "." + extension.toLowerCase());
        try {
            Files.createDirectories(dossierUploads);
            Files.copy(fichier.getInputStream(), dossierUploads.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible d'enregistrer le fichier " + nomOriginal(fichier), e);
        }
        return nom;
    }

    private void effacerFichier(String nom) {
        if (nom == null) return;
        Path cible = dossierUploads.resolve(nom).normalize();
        if (!cible.startsWith(dossierUploads)) return; // jamais en dehors du dossier
        try {
            Files.deleteIfExists(cible);
        } catch (IOException ignored) {
            // le fichier reste sur le disque : pas bloquant pour l'utilisateur
        }
    }

    private static String nomOriginal(MultipartFile f) {
        String nom = StringUtils.cleanPath(f.getOriginalFilename() == null ? "fichier" : f.getOriginalFilename());
        return Paths.get(nom).getFileName().toString();
    }

    // ------------------------------------------------------------------ Texte

    private static String nettoyer(String s) {
        if (s == null) return null;
        String t = s.strip();
        return t.isEmpty() ? null : t;
    }

    private static boolean texteVide(String html) {
        return html == null || html.replaceAll("<[^>]*>", "").replace("&nbsp;", " ").isBlank();
    }

    private static final Pattern SCRIPTS = Pattern.compile("(?is)<(script|style|iframe|object|embed)[^>]*>.*?</\\1>|<(script|iframe|object|embed)[^>]*/?>");
    private static final Pattern EVENEMENTS = Pattern.compile("(?i)\\s+on[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)");
    private static final Pattern JAVASCRIPT = Pattern.compile("(?i)(href|src)\\s*=\\s*([\"']?)\\s*javascript:");

    /**
     * Retire du HTML de l'éditeur ce qui peut exécuter du code (balises script, attributs on…, liens javascript:).
     * Suffisant pour le TP ; en production, préférer une liste blanche (bibliothèque jsoup, Safelist.relaxed()).
     */
    static String nettoyerHtml(String html) {
        if (html == null) return null;
        String propre = SCRIPTS.matcher(html).replaceAll("");
        propre = EVENEMENTS.matcher(propre).replaceAll("");
        propre = JAVASCRIPT.matcher(propre).replaceAll("$1=$2#");
        return propre.strip();
    }

    /** Libellés des tags existants, pour les suggestions du champ tags. */
    @Transactional(readOnly = true)
    public List<String> nomsCategories() {
        return tagService.tous().stream().map(Tag::getLibelle).toList();
    }

    /** Pour le bandeau de confirmation : les tags qui n'existaient pas encore. */
    @Transactional(readOnly = true)
    public List<String> tagsInexistants(Collection<String> libelles) {
        List<String> existants = nomsCategories().stream().map(String::toLowerCase).toList();
        return libelles.stream().map(ArticleService::nettoyer)
                .filter(l -> l != null && !existants.contains(l.toLowerCase()))
                .distinct().toList();
    }
}
