package org.gestionetudiants.dao.gestionFiliere;

import org.gestionetudiants.dao.model.Filiere;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IDaoFiliereImpl implements IDaoFiliere {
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

    private static final String SEARCH_FILTER =
            " WHERE code_filiere LIKE ? OR nom_filiere LIKE ? OR description LIKE ?";

    @Override
    public void addFiliere(Filiere filiere) throws SQLException {
        String sql = "INSERT INTO filiere (code_filiere, nom_filiere, description) VALUES (?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filiere.getCodeFiliere());
            ps.setString(2, filiere.getNomFiliere());
            ps.setString(3, filiere.getDescription());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Filiere> getAllFilieres() throws SQLException {
        List<Filiere> filieres = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM filiere ORDER BY id_filiere");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) filieres.add(mapRow(rs));
        }
        return filieres;
    }

    @Override
    public List<Filiere> searchFilieres(String search, int offset, int limit) throws SQLException {
        List<Filiere> filieres = new ArrayList<>();
        String sql = "SELECT * FROM filiere" + SEARCH_FILTER
                + " ORDER BY id_filiere LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) filieres.add(mapRow(rs));
            }
        }
        return filieres;
    }

    @Override
    public int countFilieres(String search) throws SQLException {
        String sql = "SELECT COUNT(*) FROM filiere" + SEARCH_FILTER;
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public Filiere getFiliereById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM filiere WHERE id_filiere = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void updateFiliere(int id, Filiere filiere) throws SQLException {
        String sql = "UPDATE filiere SET code_filiere = ?, nom_filiere = ?, description = ? "
                + "WHERE id_filiere = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filiere.getCodeFiliere());
            ps.setString(2, filiere.getNomFiliere());
            ps.setString(3, filiere.getDescription());
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteFiliere(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM filiere WHERE id_filiere = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Filiere mapRow(ResultSet rs) throws SQLException {
        Filiere filiere = new Filiere();
        filiere.setIdFiliere(rs.getInt("id_filiere"));
        filiere.setCodeFiliere(rs.getString("code_filiere"));
        filiere.setNomFiliere(rs.getString("nom_filiere"));
        filiere.setDescription(rs.getString("description"));
        return filiere;
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 3; i++) ps.setString(i, pattern);
    }
}
