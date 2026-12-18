package org.gestionetudiants.dao.model;

public class Filiere {
    private int idFiliere;
    private String codeFiliere;
    private String nomFiliere;
    private String description;

    // Constructeur vide
    public Filiere() {
    }

    // Constructeur sans ID (INSERT)
    public Filiere(String codeFiliere, String nomFiliere, String description) {
        this.codeFiliere = codeFiliere;
        this.nomFiliere = nomFiliere;
        this.description = description;
    }

    // Constructeur complet (SELECT)
    public Filiere(int idFiliere, String codeFiliere,
                   String nomFiliere, String description) {
        this.idFiliere = idFiliere;
        this.codeFiliere = codeFiliere;
        this.nomFiliere = nomFiliere;
        this.description = description;
    }

    public int getIdFiliere() {
        return idFiliere;
    }

    public void setIdFiliere(int idFiliere) {
        this.idFiliere = idFiliere;
    }

    public String getCodeFiliere() {
        return codeFiliere;
    }

    public void setCodeFiliere(String codeFiliere) {
        this.codeFiliere = codeFiliere;
    }

    public String getNomFiliere() {
        return nomFiliere;
    }

    public void setNomFiliere(String nomFiliere) {
        this.nomFiliere = nomFiliere;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Filiere{" +
                "idFiliere=" + idFiliere +
                ", codeFiliere='" + codeFiliere + '\'' +
                ", nomFiliere='" + nomFiliere + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
