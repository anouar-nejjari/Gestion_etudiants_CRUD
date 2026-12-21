package org.gestionetudiants.dao.gestionEnseignant;

import org.gestionetudiants.dao.model.Enseignant;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IDaoEnseignantImplt implements IDaoEnseignant {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_etudiant?useUnicode=true&characterEncoding=UTF-8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private static final String SELECT =
            "SELECT e.id, e.first_name_enseignant, e.last_name_enseignant, e.email, "
                    + "e.specialite, e.id_filiere, f.nom_filiere AS nomFiliere "
                    + "FROM enseignant e LEFT JOIN filiere f ON e.id_filiere = f.id_filiere";
    private static final String SEARCH_FILTER =
            " WHERE e.first_name_enseignant LIKE ? OR e.last_name_enseignant LIKE ? "
                    + "OR e.email LIKE ? OR e.specialite LIKE ? OR f.nom_filiere LIKE ?";
    private static final String COUNT_ALL =
            "SELECT COUNT(DISTINCT e.id) FROM enseignant e "
                    + "LEFT JOIN filiere f ON e.id_filiere = f.id_filiere";

    @Override
    public void addEnseignant(Enseignant enseignant) throws SQLException {
        String sql = "INSERT INTO enseignant(first_name_enseignant, last_name_enseignant, "
                + "email, specialite, id_filiere) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, enseignant.getFirstNameEnseignant());
            ps.setString(2, enseignant.getLastNameEnseignant());
            ps.setString(3, enseignant.getEmail());
            ps.setString(4, enseignant.getSpecialite());
            if (enseignant.getIdFiliere() > 0) ps.setInt(5, enseignant.getIdFiliere());
            else ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Enseignant> getAllEnseignants() throws SQLException {
        List<Enseignant> enseignants = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) enseignants.add(mapRow(rs));
        }
        return enseignants;
    }

    @Override
    public List<Enseignant> searchEnseignants(String search, int offset, int limit)
            throws SQLException {
        List<Enseignant> enseignants = new ArrayList<>();
        String sql = SELECT + SEARCH_FILTER + " ORDER BY e.id LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(6, limit);
            ps.setInt(7, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) enseignants.add(mapRow(rs));
            }
        }
        return enseignants;
    }

    @Override
    public int countEnseignants(String search) throws SQLException {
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
    public Enseignant getEnseignantById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE e.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void updateEnseignant(int id, Enseignant enseignant) throws SQLException {
        String sql = "UPDATE enseignant SET first_name_enseignant = ?, last_name_enseignant = ?, "
                + "email = ?, specialite = ?, id_filiere = ? WHERE id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, enseignant.getFirstNameEnseignant());
            ps.setString(2, enseignant.getLastNameEnseignant());
            ps.setString(3, enseignant.getEmail());
            ps.setString(4, enseignant.getSpecialite());
            if (enseignant.getIdFiliere() > 0) ps.setInt(5, enseignant.getIdFiliere());
            else ps.setNull(5, java.sql.Types.INTEGER);
            ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteEnseignant(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM enseignant WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Enseignant mapRow(ResultSet rs) throws SQLException {
        Enseignant enseignant = new Enseignant();
        enseignant.setId(rs.getInt("id"));
        enseignant.setFirstNameEnseignant(rs.getString("first_name_enseignant"));
        enseignant.setLastNameEnseignant(rs.getString("last_name_enseignant"));
        enseignant.setEmail(rs.getString("email"));
        enseignant.setSpecialite(rs.getString("specialite"));
        enseignant.setIdFiliere(rs.getInt("id_filiere"));
        enseignant.setNomFiliere(rs.getString("nomFiliere"));
        return enseignant;
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
    }
}
