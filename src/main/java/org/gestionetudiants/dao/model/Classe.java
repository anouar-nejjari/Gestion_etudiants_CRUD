package org.gestionetudiants.dao.model;

public class Classe {
    private int idClasse;
    private String nomClasse;
    private String niveau;
    private String anneeScolaire;

    // Clé étrangère vers Filiere
    private int idFiliere;
    private String nomFiliere;

    // Constructeur vide
    public Classe() {
    }

    // Constructeur sans ID (INSERT)
    public Classe(String nomClasse, String niveau,
                  String anneeScolaire, int idFiliere) {
        this.nomClasse = nomClasse;
        this.niveau = niveau;
        this.anneeScolaire = anneeScolaire;
        this.idFiliere = idFiliere;
    }

    // Constructeur complet (SELECT)
    public Classe(int idClasse, String nomClasse,
                  String niveau, String anneeScolaire, int idFiliere) {
        this.idClasse = idClasse;
        this.nomClasse = nomClasse;
        this.niveau = niveau;
        this.anneeScolaire = anneeScolaire;
        this.idFiliere = idFiliere;
    }

    public int getIdClasse() {
        return idClasse;
    }

    public void setIdClasse(int idClasse) {
        this.idClasse = idClasse;
    }

    public String getNomClasse() {
        return nomClasse;
    }

    public void setNomClasse(String nomClasse) {
        this.nomClasse = nomClasse;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getAnneeScolaire() {
        return anneeScolaire;
    }

    public void setAnneeScolaire(String anneeScolaire) {
        this.anneeScolaire = anneeScolaire;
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

    @Override
    public String toString() {
        return "Classe{" +
                "idClasse=" + idClasse +
                ", nomClasse='" + nomClasse + '\'' +
                ", niveau='" + niveau + '\'' +
                ", anneeScolaire='" + anneeScolaire + '\'' +
                ", idFiliere=" + idFiliere +
                '}';
    }
}
