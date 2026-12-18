package org.gestionetudiants.dao.model;

public class Enseignant {
    private int id;
    private String firstNameEnseignant;
    private String lastNameEnseignant;
    private String email;
    private String specialite;
    private int idFiliere;
    private String nomFiliere;

    public Enseignant(){

    }
    public Enseignant(int id, String lastNameEnseignant, String firstNameEnseignant, String email, String specialite) {
        this.id = id;
        this.lastNameEnseignant = lastNameEnseignant;
        this.firstNameEnseignant = firstNameEnseignant;
        this.email = email;
        this.specialite = specialite;
    }

    public String getFirstNameEnseignant() {
        return firstNameEnseignant;
    }

    public void setFirstNameEnseignant(String firstNameEnseignant) {
        this.firstNameEnseignant = firstNameEnseignant;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLastNameEnseignant() {
        return lastNameEnseignant;
    }

    public void setLastNameEnseignant(String lastNameEnseignant) {
        this.lastNameEnseignant = lastNameEnseignant;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public int getIdFiliere() {
        return idFiliere;
    }

    public void setIdFiliere(int idFiliere) {
        this.idFiliere = idFiliere;
    }

    public String getNomFiliere() {
        return nomFiliere;
    }

    public void setNomFiliere(String nomFiliere) {
        this.nomFiliere = nomFiliere;
    }
}
