package com.reussite.app.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.*;

/**
 * SYNTHESE (id_synthese, date_synthese, heure_validation, #id_etudiant) : le bilan du soir.
 * Règle 1 : une seule synthese par jour (date_synthese unique).
 */
@Entity
@Table(name = "synthese")
public class Synthese {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_synthese")
    private Long id;

    @Column(name = "date_synthese", nullable = false, unique = true)
    private LocalDate dateSynthese;

    /**
     * Heure à laquelle la synthèse a été validée (mise à jour à chaque enregistrement).
     */
    @Column(name = "heure_validation", nullable = false)
    private LocalTime heureValidation;

    /**
     * Effectuer (1,1) : chaque synthèse appartient à un etudiant.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etudiant", nullable = false)
    private Etudiant etudiant;

    /**
     * Répondre (1,n).
     */
    @OneToMany(mappedBy = "synthese", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reponse> reponses = new ArrayList<>();

    /**
     * Générer (0,n).
     */
    @OneToMany(mappedBy = "synthese")
    @OrderBy("id")
    private List<Tache> taches = new ArrayList<>();

    protected Synthese() {
        // pour JPA
    }

    public Synthese(Etudiant etudiant, LocalDate dateSynthese, LocalTime heureValidation) {
        this.etudiant = etudiant;
        this.dateSynthese = dateSynthese;
        this.heureValidation = heureValidation;
    }

    /**
     * Confiance du jour : réponse à la premiere question de type ECHELLE (calculée, non stockée).
     */
    public Confiance getConfiance() {
        return reponses.stream()
                .filter(r -> r.getQuestion().getType() == TypeQuestion.ECHELLE)
                .sorted(Comparator.comparingInt(a -> a.getQuestion().getOrdre()))
                .map(Reponse::getConfiance)
                .filter(Objects::nonNull)
                .findFirst().orElse(null);
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDateSynthese() {
        return dateSynthese;
    }

    public LocalTime getHeureValidation() {
        return heureValidation;
    }

    public void setHeureValidation(LocalTime heureValidation) {
        this.heureValidation = heureValidation;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public List<Reponse> getReponses() {
        return reponses;
    }

    public List<Tache> getTaches() {
        return taches;
    }
}
