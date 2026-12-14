package com.reussite.app.controller;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.reussite.app.model.StatutTache;
import com.reussite.app.model.Tache;
import com.reussite.app.repository.TacheRepository;
import com.reussite.app.service.EtudiantService;

/** Page Taches : GET /taches?statut=A_FAIRE, POST /taches/{id}/statut. */
@Controller
public class TachesController {

    private final TacheRepository taches;
    private final EtudiantService etudiantService;
    private final Clock horloge;

    public TachesController(TacheRepository taches, EtudiantService etudiantService, Clock horloge) {
        this.taches = taches;
        this.etudiantService = etudiantService;
        this.horloge = horloge;
    }

    @GetMapping("/taches")
    public String taches(@RequestParam(required = false) StatutTache statut, Model model) {
        List<Tache> liste = taches.findAll(Sort.by(Sort.Direction.DESC, "dateCreation").and(Sort.by("id")));
        if (statut != null) liste = liste.stream().filter(t -> t.getStatut() == statut).toList();

        model.addAttribute("etudiant", etudiantService.courant());
        model.addAttribute("taches", liste);
        model.addAttribute("statuts", StatutTache.values());
        model.addAttribute("statutFiltre", statut);
        return "taches";
    }

    @PostMapping("/taches/{id}/statut")
    @Transactional
    public String changerStatut(@PathVariable Long id, @RequestParam StatutTache statut, RedirectAttributes redirect) {
        taches.findById(id).ifPresent(t -> t.changerStatut(statut, LocalDate.now(horloge)));
        redirect.addFlashAttribute("successMessage", "Statut mis à jour : " + statut.getLibelle() + ".");
        return "redirect:/taches";
    }
}
