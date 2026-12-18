package org.gestionetudiants.dao.gestionFiliere;

import org.gestionetudiants.dao.model.Filiere;

import java.sql.SQLException;
import java.util.List;

public interface IDaoFiliere {
    public void addFiliere(Filiere filiere) throws SQLException;
    public List<Filiere> getAllFilieres() throws SQLException;
    public Filiere getFiliereById(int id) throws SQLException;
    public void updateFiliere(int id, Filiere filiere) throws SQLException;
    public void deleteFiliere(int id) throws SQLException;
}
