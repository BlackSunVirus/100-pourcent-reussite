package com.reussite.app.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ARTICLE (id_article, titre, description_courte, description, photo)
 *
 * RG7 : une photo au plus, stockée comme chemin vers le fichier image.
 * RG8 : 0..n pièces jointes, chacune appartenant à un seul article.
 * RG9 : supprimer un article supprime ses pièces jointes (lignes en base uniquement,
 *       les fichiers sur disque doivent être effacés par le service — décision 3 du MLD).
 */
@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_article")
    private Long id;

    @Column(name = "titre", nullable = false, length = 255)
    private String titre;

    @Column(name = "description_courte", length = 500)
    private String descriptionCourte;

    @Lob
    @Column(name = "description")
    private String description;

    /** Chemin du fichier image (RG7), null si pas de photo. */
    @Column(name = "photo", length = 500)
    private String photo;

    /**
     * Côté inverse de Joindre. cascade ALL + orphanRemoval : persister/supprimer l'article
     * persiste/supprime ses pièces jointes, et retirer une pièce de la liste la supprime.
     */
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nomFichier ASC")
    private List<PieceJointe> piecesJointes = new ArrayList<>();

    /** Requis par JPA. */
    protected Article() {
    }

    public Article(String titre) {
        this.titre = titre;
    }

    // --- Gestion de l'association bidirectionnelle (les deux côtés restent cohérents) ---

    public void ajouterPieceJointe(PieceJointe pieceJointe) {
        piecesJointes.add(pieceJointe);
        pieceJointe.setArticle(this);
    }

    public void retirerPieceJointe(PieceJointe pieceJointe) {
        piecesJointes.remove(pieceJointe);
        pieceJointe.setArticle(null);
    }

    // --- Getters / setters ---

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescriptionCourte() {
        return descriptionCourte;
    }

    public void setDescriptionCourte(String descriptionCourte) {
        this.descriptionCourte = descriptionCourte;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    /** Lecture seule : passer par ajouterPieceJointe / retirerPieceJointe. */
    public List<PieceJointe> getPiecesJointes() {
        return Collections.unmodifiableList(piecesJointes);
    }
}