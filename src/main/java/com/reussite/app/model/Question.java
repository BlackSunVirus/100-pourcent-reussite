package com.reussite.app.model;

import jakarta.persistence.*;

/**
 * QUESTION (id_question, libelle, ordre, active, type).
 * Regle 2 : questions predefinies ; on ne modifie pas une question, on la desactive (active = faux).
 *
 * "type" n'apparait pas dans le MCD mais il est necessaire pour savoir quel champ afficher
 * (texte, ajout de taches, echelle 1 a 5, duree), comme sur la maquette Reglages.
 */
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_question")
    private Long id;

    @Column(nullable = false, length = 200, updatable = false)
    private String libelle;

    @Column(nullable = false)
    private int ordre;

    @Column(nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private TypeQuestion type;

    protected Question() {
        // pour JPA
    }

    public Question(String libelle, TypeQuestion type, int ordre) {
        this.libelle = libelle;
        this.type = type;
        this.ordre = ordre;
    }

    public Long getId() { return id; }
    public String getLibelle() { return libelle; }
    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public TypeQuestion getType() { return type; }
}
