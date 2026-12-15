package com.reussite.app.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

/**
 * ARTICLE (id_article, titre, description_courte, description, photo, date_creation)
 * <p>
 * RG7 : une photo au plus, stockée comme chemin vers le fichier image.
 * RG8 : 0.n pièces jointes, chacune appartenant à un seul article.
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

    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    /**
     * Chemin du fichier image (RG7), null si pas de photo.
     */
    @Column(name = "photo", length = 500)
    private String photo;

    /**
     * Date et heure de création (RG11). Renseignée par {@link #onCreate()},
     * jamais modifiée ensuite : pas de setter, et updatable = false côté base.
     */
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    /**
     * Côté inverse de Joindre. Cascade ALL + orphanRemoval : persister/supprimer l'article
     * persiste/supprime ses pièces jointes, et retirer une pièce de la liste la supprime.
     */
    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nomFichier ASC")
    private List<PieceJointe> piecesJointes = new ArrayList<>();

    /// Tags de l'article
    @ManyToMany
    @JoinTable(name = "article_tag",
            joinColumns = @JoinColumn(name = "id_article"),
            inverseJoinColumns = @JoinColumn(name = "id_tag"))
    private Set<Tag> tags = new LinkedHashSet<>();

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
        if (dateCreation == null) dateCreation = LocalDate.now();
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

    /**
     * Lecture seule : pas de setter (RG11).
     */
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    /**
     * Lecture seule : passer par ajouterPieceJointe / retirerPieceJointe.
     */
    public List<PieceJointe> getPiecesJointes() {
        return Collections.unmodifiableList(piecesJointes);
    }

    /** AJOUT. Remplace toutes les catégories de l'article. */
    public void remplacerTags(Collection<Tag> nouveaux) {
        tags.clear();
        tags.addAll(nouveaux);
    }
}