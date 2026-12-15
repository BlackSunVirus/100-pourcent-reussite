package com.reussite.app.dto;

import com.reussite.app.model.PieceJointe;

import java.util.ArrayList;
import java.util.List;

/**
 * Données du formulaire « Nouvel article » / « Modifier l'article ».
 * Les fichiers (photo, pièces jointes) arrivent à part, en MultipartFile, dans le contrôleur.
 */
public class ArticleForm {

    /** null pour un nouvel article. */
    private Long id;
    private String titre;
    private String descriptionCourte;
    /** Corps de l'article : HTML produit par l'éditeur. */
    private String description;
    /** Libellés saisis dans le champ tags (un champ caché « tags » par chip). */
    private List<String> tags = new ArrayList<>();

    // Affichage seulement (modification d'un article existant), jamais lus depuis la requête
    private String photoActuelle;
    private List<PieceJointe> piecesActuelles = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescriptionCourte() { return descriptionCourte; }
    public void setDescriptionCourte(String descriptionCourte) { this.descriptionCourte = descriptionCourte; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags == null ? new ArrayList<>() : tags; }

    public String getPhotoActuelle() { return photoActuelle; }
    public void setPhotoActuelle(String photoActuelle) { this.photoActuelle = photoActuelle; }

    public List<PieceJointe> getPiecesActuelles() { return piecesActuelles; }
    public void setPiecesActuelles(List<PieceJointe> piecesActuelles) { this.piecesActuelles = piecesActuelles; }
}
