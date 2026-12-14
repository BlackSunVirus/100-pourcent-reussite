package com.reussite.app.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/// ETUDIANT (id\_etudiant, prenom, email, heure\_synthese).
/// Application mono-utilisateur sans compte : une seule ligne.
@Entity
@Table(name = "etudiant")
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etudiant")
    private Long id;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(length = 120)
    private String email;

    /**
     * Heure du rappel du soir (pastille "Rappel à 21:00").
     */
    @Column(name = "heure_synthese", nullable = false)
    private LocalTime heureSynthese;

    /**
     * Effectuer : un étudiant effectue 0,n syntheses.
     */
    @OneToMany(mappedBy = "etudiant")
    private List<Synthese> syntheses = new ArrayList<>();

    protected Etudiant() {
        // pour JPA
    }

    public Etudiant(String prenom, String email, LocalTime heureSynthese) {
        this.prenom = prenom;
        this.email = email;
        this.heureSynthese = heureSynthese;
    }

    /**
     * Initiale affichée dans la pastille en haut a droite.
     */
    public String getInitiales() {
        return prenom == null || prenom.isBlank() ? "?" : prenom.substring(0, 1).toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalTime getHeureSynthese() {
        return heureSynthese;
    }

    public void setHeureSynthese(LocalTime heureSynthese) {
        this.heureSynthese = heureSynthese;
    }

    public List<Synthese> getSyntheses() {
        return syntheses;
    }
}
