package com.reussite.app.dto;

import com.reussite.app.model.StatutArticle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

public class ArticleForm {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 120, message = "Le titre ne peut pas dépasser 120 caractères.")
    private String titre;

    @Size(max = 200, message = "La description courte ne peut pas dépasser 200 caractères.")
    private String description;

    private String contenu;
    private List<String> tags = new ArrayList<>();
    private String couvertureActuelle;
    private List<PieceJointeForm> piecesActuelles = new ArrayList<>();
    private MultipartFile couverture;
    private List<MultipartFile> piecesJointes = new ArrayList<>();
    private List<Long> piecesASupprimer = new ArrayList<>();
    private boolean supprimerCouverture;
    private StatutArticle statut = StatutArticle.BROUILLON;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags == null ? new ArrayList<>() : tags;
    }

    public String getCouvertureActuelle() {
        return couvertureActuelle;
    }

    public void setCouvertureActuelle(String couvertureActuelle) {
        this.couvertureActuelle = couvertureActuelle;
    }

    public List<PieceJointeForm> getPiecesActuelles() {
        return piecesActuelles;
    }

    public void setPiecesActuelles(List<PieceJointeForm> piecesActuelles) {
        this.piecesActuelles = piecesActuelles == null ? new ArrayList<>() : piecesActuelles;
    }

    public MultipartFile getCouverture() {
        return couverture;
    }

    public void setCouverture(MultipartFile couverture) {
        this.couverture = couverture;
    }

    public List<MultipartFile> getPiecesJointes() {
        return piecesJointes;
    }

    public void setPiecesJointes(List<MultipartFile> piecesJointes) {
        this.piecesJointes = piecesJointes == null ? new ArrayList<>() : piecesJointes;
    }

    public List<Long> getPiecesASupprimer() {
        return piecesASupprimer;
    }

    public void setPiecesASupprimer(List<Long> piecesASupprimer) {
        this.piecesASupprimer = piecesASupprimer == null ? new ArrayList<>() : piecesASupprimer;
    }

    public boolean isSupprimerCouverture() {
        return supprimerCouverture;
    }

    public void setSupprimerCouverture(boolean supprimerCouverture) {
        this.supprimerCouverture = supprimerCouverture;
    }

    public StatutArticle getStatut() {
        return statut;
    }

    public void setStatut(StatutArticle statut) {
        this.statut = statut;
    }

    public static class PieceJointeForm {
        private Long id;
        private String nom;
        private String taille;

        public PieceJointeForm() {
        }

        public PieceJointeForm(Long id, String nom, String taille) {
            this.id = id;
            this.nom = nom;
            this.taille = taille;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getTaille() {
            return taille;
        }

        public void setTaille(String taille) {
            this.taille = taille;
        }
    }
}