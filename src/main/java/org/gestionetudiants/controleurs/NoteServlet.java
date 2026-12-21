package org.gestionetudiants.controleurs;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gestionetudiants.dao.gestionMatier.DaoMatiereImpl;
import org.gestionetudiants.dao.gestionMatier.IDaoMatiere;
import org.gestionetudiants.dao.gestionNote.IDaoNote;
import org.gestionetudiants.dao.gestionNote.IDaoNoteImplt;
import org.gestionetudiants.dao.gestionStudent.IDaoImp;
import org.gestionetudiants.dao.gestionStudent.IDaoStudent;
import org.gestionetudiants.dao.model.Matiere;
import org.gestionetudiants.dao.model.Note;
import org.gestionetudiants.dao.model.Student;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

@WebServlet("/notes")
public class NoteServlet extends HttpServlet {
    private static final String LIST_VIEW = "/WEB-INF/views/noteList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/noteForm.jsp";
    private static final int PAGE_SIZE = 10;
    private IDaoNote notes;
    private IDaoStudent students;
    private IDaoMatiere matieres;

    @Override
    public void init() {
        notes = new IDaoNoteImplt();
        students = new IDaoImp();
        matieres = new DaoMatiereImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";
        try {
            switch (action) {
                case "new" -> showForm(request, response, new Note(), "insert");
                case "edit" -> {
                    Note note = notes.getNoteById(parseId(request.getParameter("id")));
                    if (note == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Note introuvable");
                        return;
                    }
                    showForm(request, response, note, "update");
                }
                case "list" -> showList(request, response);
                default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès aux données", e);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          Note note, String mode) throws SQLException, ServletException, IOException {
        request.setAttribute("note", note);
        request.setAttribute("mode", mode);
        request.setAttribute("students", students.getAllStudents());
        request.setAttribute("matieres", matieres.getAllMatieres());
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        takeFlash(request);

        String search = getSearchParameter(request);
        int page = parsePage(request, response);
        if (page == 0) return;
        int totalItems = notes.countNotes(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        page = Math.min(page, totalPages);

        request.setAttribute("notes", notes.searchNotes(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        setPaginationAttributes(request, search, page, totalPages, totalItems,
                "/notes", "Étudiant, matière, évaluation ou note");
        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }

    private void setPaginationAttributes(HttpServletRequest request, String search, int page,
                                         int totalPages, int totalItems, String listPath,
                                         String searchPlaceholder) {
        request.setAttribute("search", search);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("firstPage", Math.max(1, page - 2));
        request.setAttribute("lastPage", Math.min(totalPages, page + 2));
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("listPath", listPath);
        request.setAttribute("searchPlaceholder", searchPlaceholder);
    }

    private String getSearchParameter(HttpServletRequest request) {
        String search = request.getParameter("q");
        return search == null ? "" : search.trim();
    }

    private int parsePage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String value = request.getParameter("page");
        try {
            int page = value == null || value.isBlank() ? 1 : Integer.parseInt(value);
            if (page > 0) return page;
        } catch (NumberFormatException ignored) {
            // Une erreur HTTP explicite est renvoyée ci-dessous.
        }
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de page invalide");
        return 0;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "insert", "update" -> {
                    Note note = readNote(request);
                    if (action.equals("update") && note.getIdNote() < 1) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
                        return;
                    }
                    List<Student> studentChoices = students.getAllStudents();
                    List<Matiere> matiereChoices = matieres.getAllMatieres();
                    String error = validate(note, studentChoices, matiereChoices);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("note", note);
                        request.setAttribute("mode", action);
                        request.setAttribute("students", studentChoices);
                        request.setAttribute("matieres", matiereChoices);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        notes.addNote(note);
                        flash(request, "Note ajoutée avec succès", false);
                    } else {
                        notes.updateNote(note.getIdNote(), note);
                        flash(request, "Note modifiée avec succès", false);
                    }
                }
                case "delete" -> {
                    notes.deleteNote(parseId(request.getParameter("id")));
                    flash(request, "Note supprimée avec succès", false);
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/notes");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant ou valeur invalide");
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()) && !"delete".equals(action)) {
                flash(request, "Enregistrement impossible : vérifiez que l'étudiant et la matière existent toujours.", true);
                response.sendRedirect(request.getContextPath() + "/notes");
            } else {
                throw new ServletException("Erreur d'accès aux données", e);
            }
        }
    }

    private Note readNote(HttpServletRequest request) {
        Note note = new Note();
        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) note.setIdNote(parseId(id));
        note.setIdStudent(Integer.parseInt(trim(request.getParameter("idStudent"))));
        note.setIdMatiere(Integer.parseInt(trim(request.getParameter("idMatiere"))));
        note.setValeurNote(Double.parseDouble(trim(request.getParameter("valeurNote"))));
        note.setTypeEvaluation(trim(request.getParameter("typeEvaluation")));
        String date = trim(request.getParameter("dateEvaluation"));
        if (!date.isEmpty()) {
            try {
                note.setDateEvaluation(java.sql.Date.valueOf(date));
            } catch (IllegalArgumentException ignored) {
                note.setDateEvaluation(null);
            }
        }
        return note;
    }

    private String validate(Note note, List<Student> studentChoices, List<Matiere> matiereChoices) {
        if (studentChoices.stream().noneMatch(s -> s.getId() == note.getIdStudent()))
            return "Veuillez sélectionner un étudiant valide.";
        if (matiereChoices.stream().noneMatch(m -> m.getIdMatiere() == note.getIdMatiere()))
            return "Veuillez sélectionner une matière valide.";
        if (!Double.isFinite(note.getValeurNote()) || note.getValeurNote() < 0 || note.getValeurNote() > 20)
            return "La note doit être comprise entre 0 et 20.";
        if (note.getTypeEvaluation() == null || note.getTypeEvaluation().isEmpty()
                || note.getTypeEvaluation().length() > 50)
            return "Le type d'évaluation est obligatoire (50 caractères maximum).";
        Date date = note.getDateEvaluation();
        if (date == null) return "La date d'évaluation est obligatoire.";
        if (date.after(new Date())) return "La date d'évaluation ne peut pas être dans le futur.";
        return null;
    }

    private int parseId(String value) {
        int id = Integer.parseInt(value);
        if (id < 1) throw new NumberFormatException("Identifiant invalide");
        return id;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private void flash(HttpServletRequest request, String message, boolean error) {
        request.getSession().setAttribute("message", message);
        request.getSession().setAttribute("messageType", error ? "danger" : "success");
    }

    private void takeFlash(HttpServletRequest request) {
        request.setAttribute("message", request.getSession().getAttribute("message"));
        request.setAttribute("messageType", request.getSession().getAttribute("messageType"));
        request.getSession().removeAttribute("message");
        request.getSession().removeAttribute("messageType");
    }
}
