package org.gestionetudiants.dao.gestionStudent;

import org.gestionetudiants.dao.model.Student;

import java.sql.SQLException;
import java.util.List;

public interface IDaoStudent {
     void addStudent(Student student) throws SQLException;
     List<Student> getAllStudents() throws SQLException;
     List<Student> searchStudents(String search, int offset, int limit) throws SQLException;
     List<Student> searchStudents(String search) throws SQLException;
     int countStudents(String search) throws SQLException;
     Student getStudentById(int id) throws SQLException;
     void deleteStudent(int id) throws SQLException;
     void updateStudent(int id, Student student) throws SQLException;
}
