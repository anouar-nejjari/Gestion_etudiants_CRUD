package org.gestionetudiants.controleurs.studentControleur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.gestionetudiants.dao.gestionClasse.IDaoClasse;
import org.gestionetudiants.dao.gestionClasse.IDaoClasseImpl;
import org.gestionetudiants.dao.gestionStudent.IDaoImp;
import org.gestionetudiants.dao.gestionStudent.IDaoStudent;
import org.gestionetudiants.dao.model.Classe;
import org.gestionetudiants.dao.model.Student;
import org.gestionetudiants.service.StudentPdfExporter;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/students")
public class StudentServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/studentList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/studentForm.jsp";
    private static final String PRINT_VIEW = "/WEB-INF/views/studentPrint.jsp";
    private static final int PAGE_SIZE = 10;

    private IDaoStudent dao;
    private IDaoClasse classeDao;

    @Override
    public void init() {
        dao = new IDaoImp();
        classeDao = new IDaoClasseImpl();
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
                    request.setAttribute("classes", classeDao.getAllClasses());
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
                    request.setAttribute("classes", classeDao.getAllClasses());
                    request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                }
                case "print" -> showPrintList(request, response);
                case "pdf" -> downloadPdf(request, response);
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

        String search = getSearchParameter(request);

        int page;
        try {
            String pageParameter = request.getParameter("page");
            page = pageParameter == null || pageParameter.isBlank()
                    ? 1 : Integer.parseInt(pageParameter);
            if (page < 1) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de page invalide");
                return;
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de page invalide");
            return;
        }

        int totalStudents = dao.countStudents(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalStudents / PAGE_SIZE));
        page = Math.min(page, totalPages);
        int firstPage = Math.max(1, page - 2);
        int lastPage = Math.min(totalPages, page + 2);

        HttpSession session = request.getSession();
        request.setAttribute("message", session.getAttribute("message"));
        session.removeAttribute("message");

        request.setAttribute("students", dao.searchStudents(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        request.setAttribute("search", search);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("firstPage", firstPage);
        request.setAttribute("lastPage", lastPage);
        request.setAttribute("totalStudents", totalStudents);
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }

    private void showPrintList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String search = getSearchParameter(request);
        List<Student> students = dao.searchStudents(search);
        request.setAttribute("students", students);
        request.setAttribute("totalStudents", students.size());
        request.setAttribute("search", search);
        request.getRequestDispatcher(PRINT_VIEW).forward(request, response);
    }

    private void downloadPdf(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String search = getSearchParameter(request);
        byte[] pdf = StudentPdfExporter.create(dao.searchStudents(search), search);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"liste-etudiants.pdf\"");
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
    }

    private String getSearchParameter(HttpServletRequest request) {
        String search = request.getParameter("q");
        return search == null ? "" : search.trim();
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
                    List<Classe> classes = classeDao.getAllClasses();
                    String error = validate(student, classes);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("student", student);
                        request.setAttribute("mode", action);
                        request.setAttribute("classes", classes);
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
        String idClasse = request.getParameter("idClasse");
        if (idClasse != null && !idClasse.isBlank()) {
            s.setIdClasse(Integer.parseInt(idClasse));
        }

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

    private String validate(Student s, List<Classe> classes) {
        if (s.getFirstNameStudent().isEmpty()) return "Le prénom est obligatoire.";
        if (s.getLastNameStudent().isEmpty())  return "Le nom est obligatoire.";
        if (s.getDateBirthStudent() == null)   return "La date de naissance est obligatoire.";
        if (s.getDateBirthStudent().after(new java.util.Date()))
            return "La date de naissance ne peut pas être dans le futur.";
        if (s.getIdClasse() != null
                && classes.stream().noneMatch(classe -> classe.getIdClasse() == s.getIdClasse())) {
            return "Veuillez sélectionner une classe valide.";
        }
        return null;
    }

    private String trim(String v) {
        return v == null ? "" : v.trim();
    }

    private void flash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("message", message);
    }
}