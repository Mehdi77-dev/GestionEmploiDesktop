package com.jobapp.model;

public class Offre {
    private int id;
    private String titre;
    private String description;
    private String ville;
    private double salaire;
    private String contactRecruteur;
    private String competences;

    public Offre() {
    }

    public Offre(int id, String titre, String description, String ville, double salaire, String contactRecruteur,
            String competences) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.ville = ville;
        this.salaire = salaire;
        this.contactRecruteur = contactRecruteur;
        this.competences = competences;
    }

    public Offre(String titre, String description, String ville, double salaire, String contactRecruteur,
            String competences) {
        this.titre = titre;
        this.description = description;
        this.ville = ville;
        this.salaire = salaire;
        this.contactRecruteur = contactRecruteur;
        this.competences = competences;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public double getSalaire() {
        return salaire;
    }

    public void setSalaire(double salaire) {
        this.salaire = salaire;
    }

    public String getContactRecruteur() {
        return contactRecruteur;
    }

    public void setContactRecruteur(String contactRecruteur) {
        this.contactRecruteur = contactRecruteur;
    }

    public String getCompetences() {
        return competences;
    }

    public void setCompetences(String competences) {
        this.competences = competences;
    }

    @Override
    public String toString() {
        return titre + " (" + ville + ")";
    }
}
