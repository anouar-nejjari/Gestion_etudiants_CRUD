package org.gestionetudiants.dao.gestionMatier;

import org.gestionetudiants.dao.model.Matiere;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DaoMatiereImpl implements IDaoMatiere {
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
            " WHERE nameMatiere LIKE ? OR CAST(codeMatiere AS CHAR) LIKE ? "
                    + "OR CAST(coefficientMatiere AS CHAR) LIKE ?";

    @Override
    public void addMatiere(Matiere matiere) throws SQLException {
        String sql = "INSERT INTO matieres(codeMatiere, nameMatiere, coefficientMatiere, "
                + "volumeHoraireMatiere) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matiere.getCodeMatiere());
            ps.setString(2, matiere.getNameMatiere());
            ps.setInt(3, matiere.getCoefficientMatiere());
            ps.setDouble(4, matiere.getVolumeHoraireMatiere());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Matiere> getAllMatieres() throws SQLException {
        List<Matiere> matieres = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM matieres ORDER BY idMatiere");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) matieres.add(mapRow(rs));
        }
        return matieres;
    }

    @Override
    public List<Matiere> searchMatieres(String search, int offset, int limit) throws SQLException {
        List<Matiere> matieres = new ArrayList<>();
        String sql = "SELECT * FROM matieres" + SEARCH_FILTER
                + " ORDER BY idMatiere LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) matieres.add(mapRow(rs));
            }
        }
        return matieres;
    }

    @Override
    public int countMatieres(String search) throws SQLException {
        String sql = "SELECT COUNT(*) FROM matieres" + SEARCH_FILTER;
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
    public Matiere getMatiereById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM matieres WHERE idMatiere = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void updateMatiere(int id, Matiere matiere) throws SQLException {
        String sql = "UPDATE matieres SET codeMatiere = ?, nameMatiere = ?, "
                + "coefficientMatiere = ?, volumeHoraireMatiere = ? WHERE idMatiere = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matiere.getCodeMatiere());
            ps.setString(2, matiere.getNameMatiere());
            ps.setInt(3, matiere.getCoefficientMatiere());
            ps.setDouble(4, matiere.getVolumeHoraireMatiere());
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteMatiere(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM matieres WHERE idMatiere = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Matiere mapRow(ResultSet rs) throws SQLException {
        Matiere matiere = new Matiere();
        matiere.setIdMatiere(rs.getInt("idMatiere"));
        matiere.setCodeMatiere(rs.getInt("codeMatiere"));
        matiere.setNameMatiere(rs.getString("nameMatiere"));
        matiere.setCoefficientMatiere(rs.getInt("coefficientMatiere"));
        matiere.setVolumeHoraireMatiere(rs.getDouble("volumeHoraireMatiere"));
        return matiere;
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 3; i++) ps.setString(i, pattern);
    }
}
