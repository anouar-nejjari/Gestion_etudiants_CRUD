package org.gestionetudiants.dao.gestionStudent;

import org.gestionetudiants.dao.model.Student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class IDaoImp implements IDaoStudent {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_etudiant?useUnicode=true&characterEncoding=UTF-8";
    private static final String USERNAME = "root";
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
            "INSERT INTO students(firstNameStudent, lastNameStudent, dateBirthStudent, idClasse) "
                    + "VALUES (?, ?, ?, ?)";
    private static final String SELECT_ALL =
            "SELECT s.id, s.firstNameStudent, s.lastNameStudent, s.dateBirthStudent, s.idClasse, "
                    + "c.nomClasse, f.nom_filiere AS nomFiliere "
                    + "FROM students s "
                    + "LEFT JOIN Classe c ON s.idClasse = c.idClasse "
                    + "LEFT JOIN filiere f ON c.idFiliere = f.id_filiere";
    private static final String SELECT_BY_ID =
            SELECT_ALL + " WHERE s.id = ?";
    private static final String SEARCH_FILTER =
            " WHERE s.firstNameStudent LIKE ? OR s.lastNameStudent LIKE ? "
                    + "OR c.nomClasse LIKE ? OR f.nom_filiere LIKE ?";
    private static final String COUNT_ALL =
            "SELECT COUNT(DISTINCT s.id) FROM students s "
                    + "LEFT JOIN Classe c ON s.idClasse = c.idClasse "
                    + "LEFT JOIN filiere f ON c.idFiliere = f.id_filiere";
    private static final String UPDATE =
            "UPDATE students SET firstNameStudent = ?, lastNameStudent = ?, dateBirthStudent = ?, "
                    + "idClasse = ? WHERE id = ?";
    private static final String DELETE =
            "DELETE FROM students WHERE id = ?";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    @Override
    public void addStudent(Student st) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            ps.setString(1, st.getFirstNameStudent());
            ps.setString(2, st.getLastNameStudent());
            ps.setDate(3, new java.sql.Date(st.getDateBirthStudent().getTime()));
            setNullableClasseId(ps, 4, st.getIdClasse());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        }
        return students;
    }

    @Override
    public List<Student> searchStudents(String search, int offset, int limit) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = SELECT_ALL + SEARCH_FILTER + " ORDER BY s.id LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(5, limit);
            ps.setInt(6, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        }
        return students;
    }

    @Override
    public List<Student> searchStudents(String search) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = SELECT_ALL + SEARCH_FILTER + " ORDER BY s.id";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        }
        return students;
    }

    @Override
    public int countStudents(String search) throws SQLException {
        String sql = COUNT_ALL + SEARCH_FILTER;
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
    public Student getStudentById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;   // null si introuvable
            }
        }
    }

    @Override
    public void deleteStudent(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStudent(int id, Student st) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            ps.setString(1, st.getFirstNameStudent());
            ps.setString(2, st.getLastNameStudent());
            ps.setDate(3, new java.sql.Date(st.getDateBirthStudent().getTime()));
            setNullableClasseId(ps, 4, st.getIdClasse());
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    // Transforme une ligne SQL en objet Student
    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setFirstNameStudent(rs.getString("firstNameStudent"));
        s.setLastNameStudent(rs.getString("lastNameStudent"));
        s.setDateBirthStudent(rs.getDate("dateBirthStudent"));
        int idClasse = rs.getInt("idClasse");
        if (!rs.wasNull()) {
            s.setIdClasse(idClasse);
        }
        s.setNomClasse(rs.getString("nomClasse"));
        s.setNomFiliere(rs.getString("nomFiliere"));
        return s;
    }

    private void setNullableClasseId(PreparedStatement ps, int index, Integer idClasse)
            throws SQLException {
        if (idClasse == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, idClasse);
        }
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 4; i++) {
            ps.setString(i, pattern);
        }
    }
}