package org.gestionetudiants.dao.model;

public class Matiere {
    private int idMatiere;
    private int codeMatiere;
    private String nameMatiere;
    private int coefficientMatiere;
    private double volumeHoraireMatiere;

    public Matiere(){

    }
    public Matiere(int idMatiere, int codeMatiere, String nameMatiere, int coefficientMatiere, double volumeHoraireMatiere) {
        this.idMatiere = idMatiere;
        this.codeMatiere = codeMatiere;
        this.nameMatiere = nameMatiere;
        this.coefficientMatiere = coefficientMatiere;
        this.volumeHoraireMatiere = volumeHoraireMatiere;
    }

    public int getIdMatiere() {
        return idMatiere;
    }

    public void setIdMatiere(int idMatiere) {
        this.idMatiere = idMatiere;
    }

    public int getCodeMatiere() {
        return codeMatiere;
    }

    public void setCodeMatiere(int codeMatiere) {
        this.codeMatiere = codeMatiere;
    }

    public String getNameMatiere() {
        return nameMatiere;
    }

    public void setNameMatiere(String nameMatiere) {
        this.nameMatiere = nameMatiere;
    }

    public int getCoefficientMatiere() {
        return coefficientMatiere;
    }

    public void setCoefficientMatiere(int coefficientMatiere) {
        this.coefficientMatiere = coefficientMatiere;
    }

    public double getVolumeHoraireMatiere() {
        return volumeHoraireMatiere;
    }

    public void setVolumeHoraireMatiere(double volumeHoraireMatiere) {
        this.volumeHoraireMatiere = volumeHoraireMatiere;
    }

    @Override
    public String toString() {
        return "Matiere{" +
                "idMatiere=" + idMatiere +
                ", codeMatiere=" + codeMatiere +
                ", nameMatiere='" + nameMatiere + '\'' +
                ", coefficientMatiere=" + coefficientMatiere +
                ", volumeHoraireMatiere=" + volumeHoraireMatiere +
                '}';
    }
}
