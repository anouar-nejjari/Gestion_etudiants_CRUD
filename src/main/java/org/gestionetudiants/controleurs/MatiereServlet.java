package org.gestionetudiants.controleurs;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gestionetudiants.dao.gestionMatier.DaoMatiereImpl;
import org.gestionetudiants.dao.gestionMatier.IDaoMatiere;
import org.gestionetudiants.dao.model.Matiere;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/matieres")
public class MatiereServlet extends HttpServlet {
    private static final String LIST_VIEW = "/WEB-INF/views/matiereList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/matiereForm.jsp";
    private static final int PAGE_SIZE = 10;
    private IDaoMatiere dao;

    @Override
    public void init() {
        dao = new DaoMatiereImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";
        try {
            switch (action) {
                case "new" -> showForm(request, response, new Matiere(), "insert");
                case "edit" -> {
                    Matiere matiere = dao.getMatiereById(parseId(request.getParameter("id")));
                    if (matiere == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Matière introuvable");
                        return;
                    }
                    showForm(request, response, matiere, "update");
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
                          Matiere matiere, String mode) throws ServletException, IOException {
        request.setAttribute("matiere", matiere);
        request.setAttribute("mode", mode);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        takeFlash(request);

        String search = getSearchParameter(request);
        int page = parsePage(request, response);
        if (page == 0) return;
        int totalItems = dao.countMatieres(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        page = Math.min(page, totalPages);

        request.setAttribute("matieres", dao.searchMatieres(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        setPaginationAttributes(request, search, page, totalPages, totalItems,
                "/matieres", "Nom ou code matière");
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
                    Matiere matiere = readMatiere(request);
                    if (action.equals("update") && matiere.getIdMatiere() < 1) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
                        return;
                    }
                    String error = validate(matiere);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("matiere", matiere);
                        request.setAttribute("mode", action);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        dao.addMatiere(matiere);
                        flash(request, "Matière ajoutée avec succès", false);
                    } else {
                        dao.updateMatiere(matiere.getIdMatiere(), matiere);
                        flash(request, "Matière modifiée avec succès", false);
                    }
                }
                case "delete" -> {
                    dao.deleteMatiere(parseId(request.getParameter("id")));
                    flash(request, "Matière supprimée avec succès", false);
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/matieres");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant ou valeur invalide");
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()) && "delete".equals(action)) {
                flash(request, "Suppression impossible : cette matière est encore utilisée par une note.", true);
                response.sendRedirect(request.getContextPath() + "/matieres");
            } else if ("23000".equals(e.getSQLState())) {
                flash(request, "Ce code matière est déjà utilisé.", true);
                response.sendRedirect(request.getContextPath() + "/matieres");
            } else {
                throw new ServletException("Erreur d'accès aux données", e);
            }
        }
    }

    private Matiere readMatiere(HttpServletRequest request) {
        Matiere m = new Matiere();
        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) m.setIdMatiere(parseId(id));
        m.setCodeMatiere(Integer.parseInt(trim(request.getParameter("codeMatiere"))));
        m.setNameMatiere(trim(request.getParameter("nameMatiere")));
        m.setCoefficientMatiere(Integer.parseInt(trim(request.getParameter("coefficientMatiere"))));
        m.setVolumeHoraireMatiere(Double.parseDouble(trim(request.getParameter("volumeHoraireMatiere"))));
        return m;
    }

    private String validate(Matiere m) {
        if (m.getCodeMatiere() < 1) return "Le code matière doit être un entier positif.";
        if (m.getNameMatiere().isEmpty() || m.getNameMatiere().length() > 255)
            return "Le nom est obligatoire et ne peut pas dépasser 255 caractères.";
        if (m.getCoefficientMatiere() < 1) return "Le coefficient doit être supérieur à zéro.";
        if (!Double.isFinite(m.getVolumeHoraireMatiere()) || m.getVolumeHoraireMatiere() <= 0)
            return "Le volume horaire doit être un nombre positif.";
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
