package org.gestionetudiants.dao.gestionEnseignant;

import org.gestionetudiants.dao.model.Enseignant;

import java.sql.SQLException;
import java.util.List;

public interface IDaoEnseignant {
    public void addEnseignant(Enseignant enseignant) throws SQLException;
    public List<Enseignant> getAllEnseignants() throws SQLException;
    public Enseignant getEnseignantById(int id) throws SQLException;
    public void updateEnseignant(int id, Enseignant enseignant) throws SQLException;
    public void deleteEnseignant(int id) throws SQLException;
}
