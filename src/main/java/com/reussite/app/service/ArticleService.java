package com.reussite.app.service;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.model.PieceJointe;
import com.reussite.app.model.Tag;
import com.reussite.app.model.StatutArticle;
import com.reussite.app.repository.ArticleRepository;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ArticleService {

    public static final int TITRE_MAX = 255;
    public static final int DESCRIPTION_COURTE_MAX = 500;
    private static final long TAILLE_COUVERTURE_MAX = 5L * 1024 * 1024;
    private static final long TAILLE_PIECE_MAX = 20L * 1024 * 1024;
    private static final Set<String> TYPES_PHOTO = Set.of("image/jpeg", "image/png");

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

    // ------------------------------------------------------------------ Lecture

    @Transactional(readOnly = true)
    public List<Article> tous(String tag) {
        return tag == null || tag.isBlank()
                ? articles.findAllByOrderByDateCreationDescIdDesc()
                : articles.findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(tag.strip());
    }

    @Transactional(readOnly = true)
    public List<Article> tous() {
        return tous(null);
    }

    @Transactional(readOnly = true)
    public List<Article> parTag(String libelle) {
        return articles.findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(libelle);
    }

    @Transactional(readOnly = true)
    public Article trouver(Long id) {
        return articles.findWithPiecesJointesById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article introuvable."));
    }

    /** Formulaire pré-rempli pour modifier un article existant. */
    @Transactional(readOnly = true)
    public ArticleForm formulaire(Long id) {
        Article a = articles.findWithPiecesJointesAndTagsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article introuvable."));
        ArticleForm form = new ArticleForm();
        form.setId(a.getId());
        form.setTitre(a.getTitre());
        form.setDescriptionCourte(a.getDescriptionCourte());
        form.setDescription(a.getDescription());
        form.setTags(new ArrayList<>(a.getTags().stream().map(Tag::getLibelle).toList()));
        form.setPhotoActuelle(a.getPhoto());
        form.setPiecesActuelles(a.getPiecesJointes().stream()
                .map(p -> new ArticleForm.PieceJointeForm(p.getId(), p.getNomFichier(), p.getTaille())).toList());
        return form;
    }

    /** Recharge photo et pièces actuelles dans le formulaire (réaffichage après une erreur). */
    @Transactional(readOnly = true)
    public void completerAffichage(ArticleForm form) {
        if (form.getId() == null) return;
        articles.findWithPiecesJointesAndTagsById(form.getId()).ifPresent(a -> {
            form.setPhotoActuelle(a.getPhoto());
            form.setPiecesActuelles(a.getPiecesJointes().stream()
                    .map(p -> new ArticleForm.PieceJointeForm(p.getId(), p.getNomFichier(), p.getTaille())).toList());
        });
    }

    // ------------------------------------------------------------------ Vérification

    /**
     * Erreurs de saisie, par champ (clé = nom du champ dans le template), comme SyntheseService.verifier.
     * Publier demande en plus un contenu et au moins un tag ; un brouillon n'a besoin que du titre.
     */
    public Map<String, String> verifier(ArticleForm form, boolean publier, MultipartFile photo,
                                       List<MultipartFile> pieces) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        String titre = nettoyer(form.getTitre());
        if (titre == null) erreurs.put("titre", "Le titre est obligatoire.");
        else if (titre.length() > TITRE_MAX) erreurs.put("titre", "Le titre fait " + TITRE_MAX + " caractères maximum.");

        String courte = nettoyer(form.getDescriptionCourte());
        if (courte != null && courte.length() > DESCRIPTION_COURTE_MAX)
            erreurs.put("descriptionCourte", "La description fait " + DESCRIPTION_COURTE_MAX + " caractères maximum.");

        if (publier && sanitizer.estVide(form.getDescription()))
            erreurs.put("description", "Écris le contenu de l'article avant de le publier.");

        tagService.verifier(form.getTags()).ifPresent(e -> erreurs.put("tags", e));
        if (publier && !erreurs.containsKey("tags") && (form.getTags() == null
                || form.getTags().stream().allMatch(t -> nettoyer(t) == null)))
            erreurs.put("tags", "Ajoute au moins un tag pour publier.");

        if (photo != null && !photo.isEmpty()) {
            if (!TYPES_PHOTO.contains(photo.getContentType())) erreurs.put("photo", "La photo doit être une image JPG ou PNG.");
            if (photo.getSize() > TAILLE_COUVERTURE_MAX) erreurs.put("photo", "La photo ne peut pas dépasser 5 Mo.");
        }
        if (pieces != null && pieces.stream().anyMatch(f -> f != null && f.getSize() > TAILLE_PIECE_MAX))
            erreurs.put("piecesJointes", "Une pièce jointe ne peut pas dépasser 20 Mo.");
        return erreurs;
    }

    @Transactional
    public Article enregistrer(ArticleForm form, StatutArticle statut) {
        return enregistrer(form, statut, null, false, List.of(), List.of());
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
    public Article enregistrer(ArticleForm form, StatutArticle statut, MultipartFile photo, boolean supprimerPhoto,
                               List<MultipartFile> nouvellesPieces, List<Long> piecesASupprimer) {
        Map<String, String> erreurs = verifier(form, statut == StatutArticle.PUBLIE, photo, nouvellesPieces);
        if (!erreurs.isEmpty()) throw new IllegalArgumentException(erreurs.values().iterator().next());
        Article a = form.getId() == null
                ? new Article(nettoyer(form.getTitre()))
                : articles.findWithPiecesJointesAndTagsById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("Article introuvable."));

        a.setTitre(nettoyer(form.getTitre()));
        a.setDescriptionCourte(nettoyer(form.getDescriptionCourte()));
        a.setDescription(sanitizer.nettoyer(form.getDescription()));
        a.setStatut(statut);
        a.remplacerTags(tagService.resoudre(form.getTags()));

        List<String> fichiersASupprimer = new ArrayList<>();
        List<String> nouveauxFichiers = new ArrayList<>();
        try {
            boolean nouvellePhoto = photo != null && !photo.isEmpty();
            if ((nouvellePhoto || supprimerPhoto) && a.getPhoto() != null) {
                fichiersASupprimer.add(a.getPhoto());
                a.setPhoto(null);
            }
            if (nouvellePhoto) {
                String nomPhoto = stocker(photo, true);
                nouveauxFichiers.add(nomPhoto);
                a.setPhoto(nomPhoto);
            }

            if (piecesASupprimer != null && !piecesASupprimer.isEmpty()) {
                for (PieceJointe p : new ArrayList<>(a.getPiecesJointes())) {
                    if (piecesASupprimer.contains(p.getId())) {
                        fichiersASupprimer.add(p.getCheminFichier());
                        a.retirerPieceJointe(p);
                    }
                }
            }

            if (nouvellesPieces != null) {
                for (MultipartFile f : nouvellesPieces) {
                    if (f == null || f.isEmpty()) continue;
                    String chemin = stocker(f, false);
                    nouveauxFichiers.add(chemin);
                    String type = f.getContentType() == null ? "application/octet-stream" : f.getContentType();
                    a.ajouterPieceJointe(new PieceJointe(ArticleFileStorageService.nomOriginal(f), chemin, type, f.getSize()));
                }
            }
            Article sauvegarde = articles.save(a);
            supprimerApresCommit(fichiersASupprimer);
            return sauvegarde;
        } catch (RuntimeException e) {
            nouveauxFichiers.forEach(stockage::supprimer);
            throw e;
        }
    }

    /** RG9 + décision 3 : supprime l'article, ses pièces jointes en base (cascade) et tous ses fichiers. */
    @Transactional
    public void supprimer(Long id) {
        articles.findWithPiecesJointesById(id).ifPresent(a -> {
            List<String> fichiers = new ArrayList<>();
            a.getPiecesJointes().forEach(p -> fichiers.add(p.getCheminFichier()));
            if (a.getPhoto() != null) fichiers.add(a.getPhoto());
            articles.delete(a);
            supprimerApresCommit(fichiers);
        });
    }

    // ------------------------------------------------------------------ Fichiers

    private String stocker(MultipartFile fichier, boolean couverture) {
        return stockage.stocker(fichier, couverture);
    }

    private void effacerFichier(String nom) {
        stockage.supprimer(nom);
    }

    private void supprimerApresCommit(List<String> fichiers) {
        if (fichiers.isEmpty()) return;
        List<String> copie = List.copyOf(fichiers);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                copie.forEach(ArticleService.this::effacerFichier);
            }
        });
    }

    // ------------------------------------------------------------------ Texte

    private static String nettoyer(String s) {
        if (s == null) return null;
        String t = s.strip();
        return t.isEmpty() ? null : t;
    }

    public static String tailleLisible(long octets) {
        if (octets >= 1024L * 1024) return String.format("%.1f Mo", octets / (1024d * 1024));
        return Math.max(1, Math.round(octets / 1024d)) + " Ko";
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
        if (libelles == null) return List.of();
        return libelles.stream().map(ArticleService::nettoyer)
                .filter(l -> l != null && !existants.contains(l.toLowerCase()))
                .distinct().toList();
    }
}
