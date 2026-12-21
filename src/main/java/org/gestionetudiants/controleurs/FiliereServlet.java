package org.gestionetudiants.controleurs;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliere;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliereImpl;
import org.gestionetudiants.dao.model.Filiere;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/filieres")
public class FiliereServlet extends HttpServlet {
    private static final String LIST_VIEW = "/WEB-INF/views/filiereList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/filiereForm.jsp";
    private static final int PAGE_SIZE = 10;
    private IDaoFiliere dao;

    @Override
    public void init() {
        dao = new IDaoFiliereImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";
        try {
            switch (action) {
                case "new" -> showForm(request, response, new Filiere(), "insert");
                case "edit" -> {
                    Filiere filiere = dao.getFiliereById(parseId(request.getParameter("id")));
                    if (filiere == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Filière introuvable");
                        return;
                    }
                    showForm(request, response, filiere, "update");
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
                          Filiere filiere, String mode) throws ServletException, IOException {
        request.setAttribute("filiere", filiere);
        request.setAttribute("mode", mode);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        takeFlash(request);

        String search = getSearchParameter(request);
        int page = parsePage(request, response);
        if (page == 0) return;
        int totalItems = dao.countFilieres(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        page = Math.min(page, totalPages);

        request.setAttribute("filieres", dao.searchFilieres(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        setPaginationAttributes(request, search, page, totalPages, totalItems,
                "/filieres", "Code, nom ou description");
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
                    Filiere filiere = readFiliere(request);
                    if (action.equals("update") && filiere.getIdFiliere() < 1) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
                        return;
                    }
                    String error = validate(filiere);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("filiere", filiere);
                        request.setAttribute("mode", action);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        dao.addFiliere(filiere);
                        flash(request, "Filière ajoutée avec succès", false);
                    } else {
                        dao.updateFiliere(filiere.getIdFiliere(), filiere);
                        flash(request, "Filière modifiée avec succès", false);
                    }
                }
                case "delete" -> {
                    dao.deleteFiliere(parseId(request.getParameter("id")));
                    flash(request, "Filière supprimée avec succès", false);
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/filieres");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()) && "delete".equals(action)) {
                flash(request, "Suppression impossible : cette filière est encore utilisée par une classe ou un enseignant.", true);
                response.sendRedirect(request.getContextPath() + "/filieres");
            } else if ("23000".equals(e.getSQLState())) {
                flash(request, "Ce code filière est déjà utilisé.", true);
                response.sendRedirect(request.getContextPath() + "/filieres");
            } else {
                throw new ServletException("Erreur d'accès aux données", e);
            }
        }
    }

    private Filiere readFiliere(HttpServletRequest request) {
        Filiere f = new Filiere();
        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) f.setIdFiliere(parseId(id));
        f.setCodeFiliere(trim(request.getParameter("codeFiliere")));
        f.setNomFiliere(trim(request.getParameter("nomFiliere")));
        f.setDescription(trim(request.getParameter("description")));
        return f;
    }

    private String validate(Filiere f) {
        if (f.getCodeFiliere().isEmpty() || f.getCodeFiliere().length() > 20)
            return "Le code est obligatoire et ne peut pas dépasser 20 caractères.";
        if (f.getNomFiliere().isEmpty() || f.getNomFiliere().length() > 100)
            return "Le nom est obligatoire et ne peut pas dépasser 100 caractères.";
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
