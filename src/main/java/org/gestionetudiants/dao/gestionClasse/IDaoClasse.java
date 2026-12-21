package org.gestionetudiants.dao.gestionClasse;

import org.gestionetudiants.dao.model.Classe;

import java.sql.SQLException;
import java.util.List;

public interface IDaoClasse {

    /**
     * Add a new class to the database
     * @param cl the class to add
     * @throws ClassNotFoundException if the JDBC driver is not found
     * @throws SQLException if there is an error with the database connection
     */
    void addClasse(Classe cl) throws SQLException;
    public List<Classe> getAllClasses() throws SQLException;
    List<Classe> searchClasses(String search, int offset, int limit) throws SQLException;
    int countClasses(String search) throws SQLException;
    public Classe getClasseById(int id) throws SQLException;
    public void deleteClasse(int id) throws SQLException;
    public void updateClasse(int id, Classe cl) throws SQLException;
}
