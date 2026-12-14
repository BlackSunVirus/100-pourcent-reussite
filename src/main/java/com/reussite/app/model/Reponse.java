package com.reussite.app.model;

import jakarta.persistence.*;

/**
 * Association REPONDRE (#id_synthese, #id_question, contenu).
 * Règle 3 : une réponse par question active, pour chaque synthese.
 * <p>
 * Contenu selon le type de question : le texte saisi (TEXTE), le niveau 1..5 (ECHELLE),
 * le nombre de minutes (DUREE), ou null pour TACHES (les taches sont liées par GENERER).
 */
@Entity
@Table(name = "repondre")
public class Reponse {

    @EmbeddedId
    private ReponseId id;

    @MapsId("idSynthese")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_synthese")
    private Synthese synthese;

    @MapsId("idQuestion")
    @ManyToOne
    @JoinColumn(name = "id_question")
    private Question question;

    @Column(length = 2000)
    private String contenu;

    protected Reponse() {
        // pour JPA
    }

    public Reponse(Synthese synthese, Question question, String contenu) {
        this.id = new ReponseId(synthese.getId(), question.getId());
        this.synthese = synthese;
        this.question = question;
        this.contenu = contenu;
    }

    /**
     * Niveau de confiance si c'est une réponse a une question ECHELLE.
     */
    public Confiance getConfiance() {
        if (question.getType() != TypeQuestion.ECHELLE || contenu == null) return null;
        try {
            return Confiance.depuisNiveau(Integer.valueOf(contenu));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public ReponseId getId() {
        return id;
    }

    public Synthese getSynthese() {
        return synthese;
    }

    public Question getQuestion() {
        return question;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}
