package com.reussite.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * PIECE_JOINTE (id_piece_jointe, nom_fichier, chemin_fichier, type_fichier, taille, #id_article)
 *
 * Joindre : ARTICLE (0,n) — PIECE_JOINTE (1,1) → FK id_article NOT NULL, ON DELETE CASCADE.
 */
@Entity
@Table(name = "piece_jointe")
public class PieceJointe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_piece_jointe")
    private Long id;

    /** Nom d'origine du fichier, affiché à l'utilisateur. */
    @Column(name = "nom_fichier", nullable = false, length = 255)
    private String nomFichier;

    /** Chemin du fichier stocké sur disque (nom généré, pas le nom d'origine). */
    @Column(name = "chemin_fichier", nullable = false, length = 500)
    private String cheminFichier;

    /** Type MIME, ex. application/pdf. */
    @Column(name = "type_fichier", nullable = false, length = 100)
    private String typeFichier;

    /** Taille en octets. */
    @Column(name = "taille", nullable = false)
    private Long taille;

    /** Côté propriétaire de Joindre. @OnDelete génère le ON DELETE CASCADE dans le DDL (RG9). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_article", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Article article;

    /** Requis par JPA. */
    protected PieceJointe() {
    }

    public PieceJointe(String nomFichier, String cheminFichier, String typeFichier, Long taille) {
        this.nomFichier = nomFichier;
        this.cheminFichier = cheminFichier;
        this.typeFichier = typeFichier;
        this.taille = taille;
    }

    // --- Getters / setters ---

    public Long getId() {
        return id;
    }

    public String getNomFichier() {
        return nomFichier;
    }

    public void setNomFichier(String nomFichier) {
        this.nomFichier = nomFichier;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public String getTypeFichier() {
        return typeFichier;
    }

    public void setTypeFichier(String typeFichier) {
        this.typeFichier = typeFichier;
    }

    public Long getTaille() {
        return taille;
    }

    public void setTaille(Long taille) {
        this.taille = taille;
    }

    public Article getArticle() {
        return article;
    }

    /** Package-private : utiliser Article.ajouterPieceJointe / retirerPieceJointe. */
    void setArticle(Article article) {
        this.article = article;
    }
}