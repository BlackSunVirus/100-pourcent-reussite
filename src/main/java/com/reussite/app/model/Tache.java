package com.reussite.app.model;

import java.time.LocalDate;

import jakarta.persistence.*;

/**
 * TACHE (id_tache, libelle, description, date_creation, date_échéance, statut, date_realisation, #id_synthese).
 * Règle 4 : toute tâche est créée pendant une synthese (GENERER 1,1).
 * Règle 5 : date_realisation renseignée si et seulement si statut = REALISEE.
 */
@Entity
@Table(name = "tache")
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tache")
    private Long id;

    @Column(nullable = false, length = 200)
    private String libelle;

    @Column(length = 1000)
    private String description;

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutTache statut = StatutTache.A_FAIRE;

    @Column(name = "date_realisation")
    private LocalDate dateRealisation;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_synthese", nullable = false)
    private Synthese synthese;

    protected Tache() {
        // pour JPA
    }

    public Tache(Synthese synthese, String libelle) {
        this.synthese = synthese;
        this.libelle = libelle;
        this.dateCreation = synthese.getDateSynthese();
    }

    /**
     * Passe la tâche à "realisee" ce jour-là.
     */
    public void realiser(LocalDate jour) {
        this.statut = StatutTache.REALISEE;
        this.dateRealisation = jour;
    }

    /**
     * Change le statut en respectant la règle 5.
     */
    public void changerStatut(StatutTache nouveau, LocalDate jour) {
        if (nouveau == StatutTache.REALISEE) {
            realiser(jour);
        } else {
            this.statut = nouveau;
            this.dateRealisation = null;
        }
    }

    public boolean isRealisee() {
        return statut == StatutTache.REALISEE;
    }

    public Long getIdTache() { return id; }

    public Long getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public StatutTache getStatut() {
        return statut;
    }

    public LocalDate getDateRealisation() {
        return dateRealisation;
    }

    public Synthese getSynthese() {
        return synthese;
    }
}
