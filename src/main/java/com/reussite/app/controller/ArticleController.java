package com.reussite.app.controller;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private static final String VUE_FORMULAIRE = "formulaire-article";

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** Pas encore de page liste : on envoie vers la création. */
    @GetMapping
    public String liste() {
        return "redirect:/articles/nouveau";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        return afficher(new ArticleForm(), Map.of(), model);
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        return afficher(articleService.formulaire(id), Map.of(), model);
    }

    /**
     * Enregistrer le brouillon (action=brouillon) ou publier (action=publier).
     * Le modèle Article n'a pas encore de statut : les deux enregistrent, seule la vérification change
     * (publier exige un contenu et au moins un tag).
     */
    @PostMapping
    public String enregistrer(@ModelAttribute("articleForm") ArticleForm form,
                              @RequestParam(defaultValue = "brouillon") String action,
                              @RequestParam(name = "couverture", required = false) MultipartFile photo,
                              @RequestParam(name = "supprimerCouverture", defaultValue = "false") boolean supprimerPhoto,
                              @RequestParam(name = "piecesJointes", required = false) List<MultipartFile> pieces,
                              @RequestParam(name = "piecesASupprimer", required = false) List<Long> piecesASupprimer,
                              Model model, RedirectAttributes redirect) {
        boolean publier = "publier".equals(action);
        Map<String, String> erreurs = articleService.verifier(form, publier, photo);
        if (!erreurs.isEmpty()) {
            articleService.completerAffichage(form);
            model.addAttribute("errorMessage", "Vérifie les champs en rouge. Les fichiers choisis sont à resélectionner.");
            return afficher(form, erreurs, model);
        }

        List<String> nouvelles = articleService.tagsInexistants(form.getTags());
        Article article = articleService.enregistrer(form, photo, supprimerPhoto, pieces, piecesASupprimer);

        String message = publier ? "Article publié." : "Brouillon enregistré.";
        if (!nouvelles.isEmpty()) message += " Catégorie(s) créée(s) : " + String.join(", ", nouvelles) + ".";
        redirect.addFlashAttribute("successMessage", message);
        return "redirect:/articles/" + article.getId() + "/modifier";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        articleService.supprimer(id);
        redirect.addFlashAttribute("successMessage", "Article supprimé.");
        return "redirect:/articles";
    }

    private String afficher(ArticleForm form, Map<String, String> erreurs, Model model) {
        model.addAttribute("articleForm", form);
        model.addAttribute("erreurs", erreurs);
        model.addAttribute("nomsCategories", articleService.nomsCategories());
        return VUE_FORMULAIRE;
    }
}
