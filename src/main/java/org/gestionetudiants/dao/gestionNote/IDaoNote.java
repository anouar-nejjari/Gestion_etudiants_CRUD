package org.gestionetudiants.dao.gestionNote;

import org.gestionetudiants.dao.model.Matiere;
import org.gestionetudiants.dao.model.Note;

import java.sql.SQLException;
import java.util.List;

public interface IDaoNote {
    public void addNote(Note note) throws SQLException;
    public List<Note> getAllNotes() throws SQLException;
    List<Note> searchNotes(String search, int offset, int limit) throws SQLException;
    int countNotes(String search) throws SQLException;
    public Note getNoteById(int id) throws SQLException;
    public void updateNote(int id, Note note) throws SQLException;
    public void deleteNote(int id) throws SQLException;
    public List<Note> getNotesByStudent(int idStudent) throws SQLException;
    public List<Note> getNotesByMatiere(int idMatiere) throws SQLException;
}
