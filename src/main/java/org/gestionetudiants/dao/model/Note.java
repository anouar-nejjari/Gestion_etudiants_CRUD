package org.gestionetudiants.dao.model;

import java.time.LocalDate;
import java.util.Date;

public class Note {
    private int idNote;
    private int idStudent;
    private int idMatiere;
    private double valeurNote;
    private String typeEvaluation;
    private Date dateEvaluation;
    private String studentName;
    private String matiereName;

    public Note() {
    }

    public Note(int idStudent, int idNote, int idMatiere, double valeurNote, String typeEvaluation, Date dateEvaluation) {
        this.idStudent = idStudent;
        this.idNote = idNote;
        this.idMatiere = idMatiere;
        this.valeurNote = valeurNote;
        this.typeEvaluation = typeEvaluation;
        this.dateEvaluation = dateEvaluation;
    }

    public int getIdNote() {
        return idNote;
    }

    public void setIdNote(int idNote) {
        this.idNote = idNote;
    }

    public int getIdStudent() {
        return idStudent;
    }

    public void setIdStudent(int idStudent) {
        this.idStudent = idStudent;
    }

    public int getIdMatiere() {
        return idMatiere;
    }

    public void setIdMatiere(int idMatiere) {
        this.idMatiere = idMatiere;
    }

    public double getValeurNote() {
        return valeurNote;
    }

    public void setValeurNote(double valeurNote) {
        this.valeurNote = valeurNote;
    }

    public String getTypeEvaluation() {
        return typeEvaluation;
    }

    public void setTypeEvaluation(String typeEvaluation) {
        this.typeEvaluation = typeEvaluation;
    }

    public Date getDateEvaluation() {
        return dateEvaluation;
    }

    public void setDateEvaluation(Date dateEvaluation) {
        this.dateEvaluation = dateEvaluation;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getMatiereName() {
        return matiereName;
    }

    public void setMatiereName(String matiereName) {
        this.matiereName = matiereName;
    }
    public String toString() {
        return "Note{" +
                "idNote=" + idNote +
                ", idStudent=" + idStudent +
                ", idMatiere=" + idMatiere +
                ", valeurNote=" + valeurNote +
                ", typeEvaluation='" + typeEvaluation + '\'' +
                ", dateEvaluation=" + dateEvaluation +
                '}';
    }
}
