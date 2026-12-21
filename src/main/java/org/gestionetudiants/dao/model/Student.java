package org.gestionetudiants.dao.model;

import java.util.Date;

public class Student {
    private int id;
    private String firstNameStudent;
    private String lastNameStudent;
    private Date dateBirthStudent;
    private Integer idClasse;
    private String nomClasse;
    private String nomFiliere;

    public Student() {
    }
    public Student(int id, String firstNameStudent, String lastNameStudent, Date dateBirthStudent) {
        this.id = id;
        this.firstNameStudent = firstNameStudent;
        this.lastNameStudent = lastNameStudent;
        this.dateBirthStudent = dateBirthStudent;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstNameStudent() {
        return this.firstNameStudent;
    }

    public void setFirstNameStudent(String firstNameStudent) {
        this.firstNameStudent = firstNameStudent;
    }

    public String getLastNameStudent() {
        return lastNameStudent;
    }

    public void setLastNameStudent(String lastNameStudent) {
        this.lastNameStudent = lastNameStudent;
    }

    public Date getDateBirthStudent() {
        return dateBirthStudent;
    }

    public void setDateBirthStudent(Date dateBirthStudent) {
        this.dateBirthStudent = dateBirthStudent;
    }

    public Integer getIdClasse() {
        return idClasse;
    }

    public void setIdClasse(Integer idClasse) {
        this.idClasse = idClasse;
    }

    public String getNomClasse() {
        return nomClasse;
    }

    public void setNomClasse(String nomClasse) {
        this.nomClasse = nomClasse;
    }

    public String getNomFiliere() {
        return nomFiliere;
    }

    public void setNomFiliere(String nomFiliere) {
        this.nomFiliere = nomFiliere;
    }

    @Override
    public String toString() {
        return "Students{" +
                "id=" + id +
                ", firstNameStudent='" + firstNameStudent + '\'' +
                ", lastNameStudent='" + lastNameStudent + '\'' +
                ", dateBirthStudent=" + dateBirthStudent +
                '}';
    }
}
