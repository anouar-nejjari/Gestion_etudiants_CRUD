package org.gestionetudiants.dao.gestionNote;

import org.gestionetudiants.dao.model.Note;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IDaoNoteImplt implements IDaoNote {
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
            "SELECT n.idNote, n.idStudent, n.idMatiere, n.valeurNote, n.typeEvaluation, "
                    + "n.dateEvaluation, CONCAT(s.firstNameStudent, ' ', s.lastNameStudent) AS studentName, "
                    + "m.nameMatiere AS matiereName FROM notes n "
                    + "JOIN students s ON s.id = n.idStudent "
                    + "JOIN matieres m ON m.idMatiere = n.idMatiere";
    private static final String SEARCH_FILTER =
            " WHERE CONCAT(s.firstNameStudent, ' ', s.lastNameStudent) LIKE ? "
                    + "OR m.nameMatiere LIKE ? OR n.typeEvaluation LIKE ? "
                    + "OR CAST(n.valeurNote AS CHAR) LIKE ?";
    private static final String COUNT_ALL =
            "SELECT COUNT(DISTINCT n.idNote) FROM notes n "
                    + "JOIN students s ON s.id = n.idStudent "
                    + "JOIN matieres m ON m.idMatiere = n.idMatiere";

    @Override
    public void addNote(Note note) throws SQLException {
        String sql = "INSERT INTO notes(idStudent, idMatiere, valeurNote, typeEvaluation, dateEvaluation) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, note.getIdStudent());
            ps.setInt(2, note.getIdMatiere());
            ps.setDouble(3, note.getValeurNote());
            ps.setString(4, note.getTypeEvaluation());
            ps.setDate(5, new java.sql.Date(note.getDateEvaluation().getTime()));
            ps.executeUpdate();
        }
    }

    @Override
    public List<Note> getAllNotes() throws SQLException {
        List<Note> notes = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY n.idNote");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) notes.add(mapRow(rs));
        }
        return notes;
    }

    @Override
    public List<Note> searchNotes(String search, int offset, int limit) throws SQLException {
        List<Note> notes = new ArrayList<>();
        String sql = SELECT + SEARCH_FILTER + " ORDER BY n.idNote LIMIT ? OFFSET ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setSearchParameters(ps, search);
            ps.setInt(5, limit);
            ps.setInt(6, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) notes.add(mapRow(rs));
            }
        }
        return notes;
    }

    @Override
    public int countNotes(String search) throws SQLException {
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
    public Note getNoteById(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE n.idNote = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void updateNote(int id, Note note) throws SQLException {
        String sql = "UPDATE notes SET idStudent = ?, idMatiere = ?, valeurNote = ?, "
                + "typeEvaluation = ?, dateEvaluation = ? WHERE idNote = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, note.getIdStudent());
            ps.setInt(2, note.getIdMatiere());
            ps.setDouble(3, note.getValeurNote());
            ps.setString(4, note.getTypeEvaluation());
            ps.setDate(5, new java.sql.Date(note.getDateEvaluation().getTime()));
            ps.setInt(6, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void deleteNote(int id) throws SQLException {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM notes WHERE idNote = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Note> getNotesByStudent(int idStudent) throws SQLException {
        return getNotesBy("n.idStudent", idStudent);
    }

    @Override
    public List<Note> getNotesByMatiere(int idMatiere) throws SQLException {
        return getNotesBy("n.idMatiere", idMatiere);
    }

    private List<Note> getNotesBy(String column, int id) throws SQLException {
        List<Note> notes = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE " + column + " = ?");
             ) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) notes.add(mapRow(rs));
            }
        }
        return notes;
    }

    private Note mapRow(ResultSet rs) throws SQLException {
        Note note = new Note();
        note.setIdNote(rs.getInt("idNote"));
        note.setIdStudent(rs.getInt("idStudent"));
        note.setIdMatiere(rs.getInt("idMatiere"));
        note.setValeurNote(rs.getDouble("valeurNote"));
        note.setTypeEvaluation(rs.getString("typeEvaluation"));
        note.setDateEvaluation(rs.getDate("dateEvaluation"));
        note.setStudentName(rs.getString("studentName"));
        note.setMatiereName(rs.getString("matiereName"));
        return note;
    }

    private void setSearchParameters(PreparedStatement ps, String search) throws SQLException {
        String pattern = "%" + search + "%";
        for (int i = 1; i <= 4; i++) ps.setString(i, pattern);
    }
}
