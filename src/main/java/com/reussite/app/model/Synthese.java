package com.reussite.app.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/**
 * SYNTHESE (id_synthese, date_synthese, heure_validation, #id_etudiant) : le bilan du soir.
 * Regle 1 : une seule synthese par jour (date_synthese unique).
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

    /** Heure a laquelle la synthese a ete validee (mise a jour a chaque enregistrement). */
    @Column(name = "heure_validation", nullable = false)
    private LocalTime heureValidation;

    /** Effectuer (1,1) : chaque synthese appartient a un etudiant. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etudiant", nullable = false)
    private Etudiant etudiant;

    /** Repondre (1,n). */
    @OneToMany(mappedBy = "synthese", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reponse> reponses = new ArrayList<>();

    /** Generer (0,n). */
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

    /** Confiance du jour : reponse a la premiere question de type ECHELLE (calculee, non stockee). */
    public Confiance getConfiance() {
        return reponses.stream()
                .filter(r -> r.getQuestion().getType() == TypeQuestion.ECHELLE)
                .sorted((a, b) -> Integer.compare(a.getQuestion().getOrdre(), b.getQuestion().getOrdre()))
                .map(Reponse::getConfiance)
                .filter(c -> c != null)
                .findFirst().orElse(null);
    }

    public Long getId() { return id; }
    public LocalDate getDateSynthese() { return dateSynthese; }
    public LocalTime getHeureValidation() { return heureValidation; }
    public void setHeureValidation(LocalTime heureValidation) { this.heureValidation = heureValidation; }
    public Etudiant getEtudiant() { return etudiant; }
    public List<Reponse> getReponses() { return reponses; }
    public List<Tache> getTaches() { return taches; }
}
