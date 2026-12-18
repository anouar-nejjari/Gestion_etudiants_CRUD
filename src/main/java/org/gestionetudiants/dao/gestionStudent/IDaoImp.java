package org.gestionetudiants.dao.gestionStudent;

import org.gestionetudiants.dao.model.Student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
            "INSERT INTO students(firstNameStudent, lastNameStudent, dateBirthStudent) VALUES (?, ?, ?)";
    private static final String SELECT_ALL =
            "SELECT id, firstNameStudent, lastNameStudent, dateBirthStudent FROM students";
    private static final String SELECT_BY_ID =
            SELECT_ALL + " WHERE id = ?";
    private static final String UPDATE =
            "UPDATE students SET firstNameStudent = ?, lastNameStudent = ?, dateBirthStudent = ? WHERE id = ?";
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
            ps.setInt(4, id);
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
        return s;
    }
}