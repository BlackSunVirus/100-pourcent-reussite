package com.reussite.app.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ARTICLE (id_article, titre, description_courte, description, photo, date_creation)
 * <p>
 * RG7 : une photo au plus, stockée comme chemin vers le fichier image.
 * RG8 : 0..n pièces jointes, chacune appartenant à un seul article.
 * RG9 : supprimer un article supprime ses pièces jointes (lignes en base uniquement,
 * les fichiers sur disque doivent être effacés par le service — décision 3 du MLD).
 * RG11 : la date de création est fixée à l'enregistrement et ne change plus (décision 6 du MLD).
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

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDate dateCreation;

    /**
     * Chemin du fichier image (RG7), null si pas de photo.
     */
    @Column(name = "photo", length = 500)
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    private StatutArticle statut = StatutArticle.BROUILLON;

    @ManyToMany
    @OrderBy("libelle ASC")
    @JoinTable(name = "article_tag",
            joinColumns = @JoinColumn(name = "id_article"),
            inverseJoinColumns = @JoinColumn(name = "id_tag"))
    private Set<Tag> tags = new LinkedHashSet<>();


    /**
     * Côté inverse de Joindre. Cascade ALL + orphanRemoval : persister/supprimer l'article
     * persiste/supprime ses pièces jointes, et retirer une pièce de la liste la supprime.
     */
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nomFichier ASC")
    private List<PieceJointe> piecesJointes = new ArrayList<>();

    /**
     * Requis par JPA.
     */
    protected Article() {
    }

    public Article(String titre) {
        this.titre = titre;
    }

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDate.now();
        }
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

    public void ajouterTag(Tag tag) {
        tags.add(tag);
    }

    public void retirerTag(Tag tag) {
        tags.remove(tag);
    }

    // --- Getters / setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public StatutArticle getStatut() {
        return statut == null ? StatutArticle.BROUILLON : statut;
    }

    public void setStatut(StatutArticle statut) {
        this.statut = statut;
    }

    public Set<Tag> getTags() {
        return Collections.unmodifiableSet(tags);
    }

    /** Lecture seule : passer par ajouterPieceJointe / retirerPieceJointe. */
    public List<PieceJointe> getPiecesJointes() {
        return Collections.unmodifiableList(piecesJointes);
    }

    /** AJOUT. Remplace toutes les catégories de l'article. */
    public void remplacerTags(Collection<Tag> nouveaux) {
        tags.clear();
        tags.addAll(nouveaux);
    }
}