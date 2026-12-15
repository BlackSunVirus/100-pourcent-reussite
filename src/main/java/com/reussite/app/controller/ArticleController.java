package com.reussite.app.controller;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.model.PieceJointe;
import com.reussite.app.model.StatutArticle;
import com.reussite.app.service.ArticleContentSanitizer;
import com.reussite.app.service.ArticleFileStorageService;
import com.reussite.app.service.ArticleService;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.TagService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final ArticleContentSanitizer sanitizer;
    private final TagService tagService;
    private final ArticleFileStorageService stockage;
    private final EtudiantService etudiantService;

    public ArticleController(ArticleService articleService, ArticleContentSanitizer sanitizer, TagService tagService,
                             ArticleFileStorageService stockage, EtudiantService etudiantService) {
        this.articleService = articleService;
        this.sanitizer = sanitizer;
        this.tagService = tagService;
        this.stockage = stockage;
        this.etudiantService = etudiantService;
    }

    @GetMapping("/articles")
    public String liste(@RequestParam(required = false) String tag, Model model) {
        List<Article> liste = articleService.tous(tag);
        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("articles", liste);
        model.addAttribute("extraits", liste.stream().collect(Collectors.toMap(
                Article::getId, article -> sanitizer.texte(article.getDescription()))));
        model.addAttribute("tagsDisponibles", tagService.tous());
        model.addAttribute("tagActif", tag);
        return "articles";
    }

    @GetMapping("/articles/nouveau")
    public String nouveau(Model model) {
        preparerPageFormulaire(model, new ArticleForm(), Map.of());
        return "formulaire-article";
    }

    @GetMapping("/articles/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        preparerPageFormulaire(model, articleService.formulaire(id), Map.of());
        return "formulaire-article";
    }

    @PostMapping("/articles")
    public String enregistrer(@ModelAttribute("articleForm") ArticleForm form,
                              @RequestParam(defaultValue = "brouillon") String action,
                              @RequestParam(name = "couverture", required = false) MultipartFile couverture,
                              @RequestParam(name = "supprimerCouverture", defaultValue = "false") boolean supprimerCouverture,
                              @RequestParam(name = "piecesJointes", required = false) List<MultipartFile> pieces,
                              @RequestParam(name = "piecesASupprimer", required = false) List<Long> piecesASupprimer,
                              Model model, RedirectAttributes redirect) {
        boolean publier = "publier".equals(action);
        StatutArticle statut = publier ? StatutArticle.PUBLIE : StatutArticle.BROUILLON;
        form.setStatut(statut);

        Map<String, String> erreurs = articleService.verifier(form, publier, couverture, pieces);
        if (!"publier".equals(action) && !"brouillon".equals(action)) {
            erreurs.put("action", "Action de formulaire invalide.");
        }
        if (!erreurs.isEmpty()) {
            form.setDescription(sanitizer.nettoyer(form.getDescription()));
            articleService.completerAffichage(form);
            model.addAttribute("errorMessage", "Vérifie les champs signalés avant d’enregistrer.");
            preparerPageFormulaire(model, form, erreurs);
            return "formulaire-article";
        }

        List<String> nouveauxTags = articleService.tagsInexistants(form.getTags());
        try {
            Article article = articleService.enregistrer(form, statut, couverture, supprimerCouverture,
                    pieces, piecesASupprimer);
            String message = publier ? "Article publié." : "Brouillon enregistré.";
            if (!nouveauxTags.isEmpty()) message += " Catégorie(s) créée(s) : " + String.join(", ", nouveauxTags) + ".";
            redirect.addFlashAttribute("successMessage", message);
            return "redirect:/articles/" + article.getId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            preparerPageFormulaire(model, form, Map.of("photo", e.getMessage()));
            return "formulaire-article";
        }
    }

    @GetMapping("/articles/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.courant());
        Article article = articleService.trouver(id);
        model.addAttribute("article", article);
        model.addAttribute("contenuArticle", sanitizer.nettoyer(article.getDescription()));
        model.addAttribute("taillesPieces", article.getPiecesJointes().stream().collect(Collectors.toMap(
                PieceJointe::getId, piece -> ArticleService.tailleLisible(piece.getTaille()))));
        return "article-detail";
    }

    @PostMapping("/articles/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        articleService.supprimer(id);
        redirect.addFlashAttribute("successMessage", "Article supprimé.");
        return "redirect:/articles";
    }

    @GetMapping("/articles/{articleId}/pieces-jointes/{pieceId}")
    public ResponseEntity<Resource> telecharger(@PathVariable Long articleId, @PathVariable Long pieceId) {
        Article article;
        try {
            article = articleService.trouver(articleId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
        PieceJointe piece = article.getPiecesJointes().stream()
                .filter(p -> p.getId().equals(pieceId)).findFirst().orElse(null);
        if (piece == null) return ResponseEntity.notFound().build();

        Path fichier = stockage.dossier().resolve(piece.getCheminFichier()).normalize();
        if (!fichier.startsWith(stockage.dossier()) || !Files.isRegularFile(fichier)) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(fichier);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(piece.getNomFichier(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(mediaType(piece.getTypeFichier()))
                .body(resource);
    }

    private void preparerPageFormulaire(Model model, ArticleForm form, Map<String, String> erreurs) {
        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("articleForm", form);
        model.addAttribute("erreurs", erreurs);
        model.addAttribute("nomsCategories", articleService.nomsCategories());
    }

    private static MediaType mediaType(String type) {
        try {
            return MediaType.parseMediaType(type);
        } catch (IllegalArgumentException e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
