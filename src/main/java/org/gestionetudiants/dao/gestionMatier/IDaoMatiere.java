package org.gestionetudiants.dao.gestionMatier;

import org.gestionetudiants.dao.model.Matiere;

import java.sql.SQLException;
import java.util.List;

public interface IDaoMatiere {
    public void addMatiere(Matiere matiere) throws SQLException;
    public List<Matiere> getAllMatieres() throws SQLException;
    List<Matiere> searchMatieres(String search, int offset, int limit) throws SQLException;
    int countMatieres(String search) throws SQLException;
    public Matiere getMatiereById(int id) throws SQLException;
    public void updateMatiere(int id, Matiere matiere) throws SQLException;
    public void deleteMatiere(int id) throws SQLException;
}
