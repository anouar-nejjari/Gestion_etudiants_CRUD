package org.gestionetudiants.controleurs.studentControleur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.gestionetudiants.dao.gestionStudent.IDaoImp;
import org.gestionetudiants.dao.gestionStudent.IDaoStudent;
import org.gestionetudiants.dao.model.Student;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/studentList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/studentForm.jsp";

    private IDaoStudent dao;

    @Override
    public void init() {
        dao = new IDaoImp();
    }

    // ---------------------------------------------------------------- READ
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "new" -> {
                    request.setAttribute("student", new Student());
                    request.setAttribute("mode", "insert");
                    request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                }
                case "edit" -> {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Student student = dao.getStudentById(id);
                    if (student == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Étudiant introuvable");
                        return;
                    }
                    request.setAttribute("student", student);
                    request.setAttribute("mode", "update");
                    request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                }
                default -> showList(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
        } catch (SQLException e) {
            // Remonte l'erreur : la trace complète s'affiche dans la console Tomcat
            throw new ServletException("Erreur d'accès aux données", e);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session = request.getSession();
        request.setAttribute("message", session.getAttribute("message"));
        session.removeAttribute("message");

        request.setAttribute("students", dao.getAllStudents());
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }

    // ------------------------------------------------- CREATE / UPDATE / DELETE
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "";

        try {
            switch (action) {
                case "insert", "update" -> {
                    Student student = readStudent(request);
                    String error = validate(student);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("student", student);
                        request.setAttribute("mode", action);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        dao.addStudent(student);
                        flash(request, "Étudiant ajouté avec succès");
                    } else {
                        dao.updateStudent(student.getId(), student);
                        flash(request, "Étudiant modifié avec succès");
                    }
                }
                case "delete" -> {
                    dao.deleteStudent(Integer.parseInt(request.getParameter("id")));
                    flash(request, "Étudiant supprimé avec succès");
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            // Post / Redirect / Get
            response.sendRedirect(request.getContextPath() + "/students");

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès aux données", e);
        }
    }

    // ------------------------------------------------------------- utilitaires
    private Student readStudent(HttpServletRequest request) {
        Student s = new Student();

        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) {
            s.setId(Integer.parseInt(id));
        }
        s.setFirstNameStudent(trim(request.getParameter("firstNameStudent")));
        s.setLastNameStudent(trim(request.getParameter("lastNameStudent")));

        try {
            String d = request.getParameter("dateBirthStudent");
            if (d != null && !d.isBlank()) {
                s.setDateBirthStudent(java.sql.Date.valueOf(d));
            }
        } catch (IllegalArgumentException e) {
            // format invalide : la date reste null et validate() le signalera
        }
        return s;
    }

    private String validate(Student s) {
        if (s.getFirstNameStudent().isEmpty()) return "Le prénom est obligatoire.";
        if (s.getLastNameStudent().isEmpty())  return "Le nom est obligatoire.";
        if (s.getDateBirthStudent() == null)   return "La date de naissance est obligatoire.";
        if (s.getDateBirthStudent().after(new java.util.Date()))
            return "La date de naissance ne peut pas être dans le futur.";
        return null;
    }

    private String trim(String v) {
        return v == null ? "" : v.trim();
    }

    private void flash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("message", message);
    }
}