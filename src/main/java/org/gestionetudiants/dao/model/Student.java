package org.gestionetudiants.dao.model;

import java.util.Date;

public class Student {
    private int id;
    private String firstNameStudent;
    private String lastNameStudent;
    private Date dateBirthStudent;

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
