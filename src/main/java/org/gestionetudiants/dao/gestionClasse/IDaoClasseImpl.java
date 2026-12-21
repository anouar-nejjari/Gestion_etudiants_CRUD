package org.gestionetudiants.dao.gestionClasse;

import org.gestionetudiants.dao.model.Classe;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IDaoClasseImpl implements IDaoClasse {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_etudiant?useUnicode=true&characterEncoding=UTF-8";
    private static final String ROOT = "root";
    private static final String PASSWORD = "";

    // Chargement explicite du pilote : indispensable dans Tomcat
    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "Pilote MySQL introuvable dans WEB-INF/lib : " + e);
        }
    }

    private static final String INSERT =
            "INSERT INTO Classe(nomClasse, niveau, anneeScolaire, idFiliere) VALUES (?, ?, ?, ?)";
    private static final String SELECT_ALL =
            "SELECT c.idClasse, c.nomClasse, c.niveau, c.anneeScolaire, c.idFiliere, "
                    + "f.nom_filiere AS nomFiliere FROM Classe c "
                    + "LEFT JOIN filiere f ON c.idFiliere = f.id_filiere";
    private static final String SELECT_BY_ID =
            SELECT_ALL + " WHERE c.idClasse = ?";
    private static final String SEARCH_FILTER =
            " WHERE c.nomClasse LIKE ? OR c.niveau LIKE ? OR c.anneeScolaire LIKE ? "
                    + "OR f.nom_filiere LIKE ?";
    private static final String COUNT_ALL =
            "SELECT COUNT(DISTINCT c.idClasse) FROM Classe c "
                    + "LEFT JOIN filiere f ON c.idFiliere = f.id_filiere";
    private static final String UPDATE =
            "UPDATE Classe SET nomClasse = ?, niveau = ?, anneeScolaire = ?, idFiliere = ? "
                    + "WHERE idClasse = ?";
    private static final String DELETE =
            "DELETE FROM Classe WHERE idClasse = ?";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, ROOT, PASSWORD);
    }

    @Override
    public void addClasse(Classe cl) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, cl.getNomClasse());
            ps.setString(2, cl.getNiveau());
            ps.setString(3, cl.getAnneeScolaire());
            ps.setInt(4, cl.getIdFiliere());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Classe> getAllClasses() throws SQLException {
        List<Classe> classes = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                classes.add(mapRow(rs));
            }
        }
        return classes;
    }

    @Override
    public List<Classe> searchClasses(String search, int offset, int limit) throws SQLException {
        List<Classe> classes = new ArrayList<>();
        String sql = SELECT_ALL + SEARCH_FILTER + " ORDER BY c.idClasse LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(5, limit);
            ps.setInt(6, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) classes.add(mapRow(rs));
            }
        }
        return classes;
    }

    @Override
    public int countClasses(String search) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(COUNT_ALL + SEARCH_FILTER)) {
            setSearchParameters(ps, search);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public Classe getClasseById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;   // null si introuvable
            }
        }
    }

    @Override
    public void deleteClasse(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateClasse(int id, Classe cl) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, cl.getNomClasse());
            ps.setString(2, cl.getNiveau());
            ps.setString(3, cl.getAnneeScolaire());
            ps.setInt(4, cl.getIdFiliere());
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    // Transforme une ligne SQL en objet Classe
    private Classe mapRow(ResultSet rs) throws SQLException {
        Classe c = new Classe();
        c.setIdClasse(rs.getInt("idClasse"));
        c.setNomClasse(rs.getString("nomClasse"));
        c.setNiveau(rs.getString("niveau"));
        c.setAnneeScolaire(rs.getString("anneeScolaire"));
        c.setIdFiliere(rs.getInt("idFiliere"));
        c.setNomFiliere(rs.getString("nomFiliere"));
        return c;
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
    }
}