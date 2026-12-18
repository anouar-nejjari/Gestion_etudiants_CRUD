package org.gestionetudiants.dao.gestionStudent;

import org.gestionetudiants.dao.model.Student;

import java.sql.SQLException;
import java.util.List;

public interface IDaoStudent {
     void addStudent(Student student) throws SQLException;
     List<Student> getAllStudents() throws SQLException;
     Student getStudentById(int id) throws SQLException;
     void deleteStudent(int id) throws SQLException;
     void updateStudent(int id, Student student) throws SQLException;
}
