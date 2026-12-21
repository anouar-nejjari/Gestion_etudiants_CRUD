package org.gestionetudiants.controleurs;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gestionetudiants.dao.gestionEnseignant.IDaoEnseignant;
import org.gestionetudiants.dao.gestionEnseignant.IDaoEnseignantImplt;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliere;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliereImpl;
import org.gestionetudiants.dao.model.Enseignant;
import org.gestionetudiants.dao.model.Filiere;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/enseignants")
public class EnseignantServlet extends HttpServlet {
    private static final String LIST_VIEW = "/WEB-INF/views/enseignantList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/enseignantForm.jsp";
    private static final int PAGE_SIZE = 10;
    private IDaoEnseignant enseignants;
    private IDaoFiliere filieres;

    @Override
    public void init() {
        enseignants = new IDaoEnseignantImplt();
        filieres = new IDaoFiliereImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";
        try {
            switch (action) {
                case "new" -> showForm(request, response, new Enseignant(), "insert");
                case "edit" -> {
                    Enseignant enseignant = enseignants.getEnseignantById(parseId(request.getParameter("id")));
                    if (enseignant == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Enseignant introuvable");
                        return;
                    }
                    showForm(request, response, enseignant, "update");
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
                          Enseignant enseignant, String mode)
            throws SQLException, ServletException, IOException {
        request.setAttribute("enseignant", enseignant);
        request.setAttribute("mode", mode);
        request.setAttribute("filieres", filieres.getAllFilieres());
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        takeFlash(request);

        String search = getSearchParameter(request);
        int page = parsePage(request, response);
        if (page == 0) return;
        int totalItems = enseignants.countEnseignants(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        page = Math.min(page, totalPages);

        request.setAttribute("enseignants",
                enseignants.searchEnseignants(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        setPaginationAttributes(request, search, page, totalPages, totalItems,
                "/enseignants", "Nom, prénom, e-mail, spécialité ou filière");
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
                    Enseignant enseignant = readEnseignant(request);
                    if (action.equals("update") && enseignant.getId() < 1) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
                        return;
                    }
                    List<Filiere> choices = filieres.getAllFilieres();
                    String error = validate(enseignant, choices);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("enseignant", enseignant);
                        request.setAttribute("mode", action);
                        request.setAttribute("filieres", choices);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        enseignants.addEnseignant(enseignant);
                        flash(request, "Enseignant ajouté avec succès", false);
                    } else {
                        enseignants.updateEnseignant(enseignant.getId(), enseignant);
                        flash(request, "Enseignant modifié avec succès", false);
                    }
                }
                case "delete" -> {
                    enseignants.deleteEnseignant(parseId(request.getParameter("id")));
                    flash(request, "Enseignant supprimé avec succès", false);
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/enseignants");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant ou valeur invalide");
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()) && e.getErrorCode() == 1062) {
                flash(request, "Impossible d'enregistrer : l'adresse e-mail est déjà utilisée.", true);
                response.sendRedirect(request.getContextPath() + "/enseignants");
            } else if ("23000".equals(e.getSQLState())) {
                flash(request, "Enregistrement impossible : vérifiez la filière sélectionnée.", true);
                response.sendRedirect(request.getContextPath() + "/enseignants");
            } else {
                throw new ServletException("Erreur d'accès aux données", e);
            }
        }
    }

    private Enseignant readEnseignant(HttpServletRequest request) {
        Enseignant e = new Enseignant();
        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) e.setId(parseId(id));
        e.setFirstNameEnseignant(trim(request.getParameter("firstNameEnseignant")));
        e.setLastNameEnseignant(trim(request.getParameter("lastNameEnseignant")));
        e.setEmail(trim(request.getParameter("email")));
        e.setSpecialite(trim(request.getParameter("specialite")));
        String idFiliere = request.getParameter("idFiliere");
        e.setIdFiliere(idFiliere == null || idFiliere.isBlank() ? 0 : parseId(idFiliere));
        return e;
    }

    private String validate(Enseignant e, List<Filiere> choices) {
        if (e.getFirstNameEnseignant().isEmpty() || e.getFirstNameEnseignant().length() > 50)
            return "Le prénom est obligatoire et ne peut pas dépasser 50 caractères.";
        if (e.getLastNameEnseignant().isEmpty() || e.getLastNameEnseignant().length() > 50)
            return "Le nom est obligatoire et ne peut pas dépasser 50 caractères.";
        if (e.getEmail().isEmpty() || e.getEmail().length() > 100
                || !e.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            return "Veuillez saisir une adresse e-mail valide (100 caractères maximum).";
        if (e.getSpecialite().isEmpty() || e.getSpecialite().length() > 100)
            return "La spécialité est obligatoire et ne peut pas dépasser 100 caractères.";
        if (e.getIdFiliere() > 0
                && choices.stream().noneMatch(f -> f.getIdFiliere() == e.getIdFiliere()))
            return "Veuillez choisir une filière valide.";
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
