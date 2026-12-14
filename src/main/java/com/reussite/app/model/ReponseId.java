package com.reussite.app.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Cle de REPONDRE : (id_synthese, id_question). */
@Embeddable
public class ReponseId implements Serializable {

    @Column(name = "id_synthese")
    private Long idSynthese;

    @Column(name = "id_question")
    private Long idQuestion;

    protected ReponseId() {
    }

    public ReponseId(Long idSynthese, Long idQuestion) {
        this.idSynthese = idSynthese;
        this.idQuestion = idQuestion;
    }

    public Long getIdSynthese() { return idSynthese; }
    public Long getIdQuestion() { return idQuestion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReponseId other)) return false;
        return Objects.equals(idSynthese, other.idSynthese) && Objects.equals(idQuestion, other.idQuestion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSynthese, idQuestion);
    }
}
