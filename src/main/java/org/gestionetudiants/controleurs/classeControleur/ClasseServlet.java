package org.gestionetudiants.controleurs.classeControleur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.gestionetudiants.dao.gestionClasse.IDaoClasse;
import org.gestionetudiants.dao.gestionClasse.IDaoClasseImpl;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliere;
import org.gestionetudiants.dao.gestionFiliere.IDaoFiliereImpl;
import org.gestionetudiants.dao.model.Classe;
import org.gestionetudiants.dao.model.Filiere;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/classes")
public class ClasseServlet extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/classeList.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/classeForm.jsp";
    private static final int PAGE_SIZE = 10;

    private IDaoClasse classeDao;
    private IDaoFiliere filiereDao;

    @Override
    public void init() {
        classeDao = new IDaoClasseImpl();
        filiereDao = new IDaoFiliereImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "new" -> showForm(request, response, new Classe(), "insert");
                case "edit" -> {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Classe classe = classeDao.getClasseById(id);
                    if (classe == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Classe introuvable");
                        return;
                    }
                    showForm(request, response, classe, "update");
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
                          Classe classe, String mode)
            throws SQLException, ServletException, IOException {
        request.setAttribute("classe", classe);
        request.setAttribute("mode", mode);
        request.setAttribute("filieres", filiereDao.getAllFilieres());
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Object message = request.getSession().getAttribute("message");
        request.setAttribute("message", message);
        request.getSession().removeAttribute("message");

        String search = getSearchParameter(request);
        int page = parsePage(request, response);
        if (page == 0) return;
        int totalItems = classeDao.countClasses(search);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        page = Math.min(page, totalPages);

        request.setAttribute("classes", classeDao.searchClasses(search, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        setPaginationAttributes(request, search, page, totalPages, totalItems,
                "/classes", "Nom, niveau, année ou filière");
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
                    Classe classe = readClasse(request);
                    if (action.equals("update") && classe.getIdClasse() < 1) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
                        return;
                    }
                    List<Filiere> filieres = filiereDao.getAllFilieres();
                    String error = validate(classe, filieres);
                    if (error != null) {
                        request.setAttribute("error", error);
                        request.setAttribute("classe", classe);
                        request.setAttribute("mode", action);
                        request.setAttribute("filieres", filieres);
                        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                        return;
                    }
                    if (action.equals("insert")) {
                        classeDao.addClasse(classe);
                        flash(request, "Classe ajoutée avec succès");
                    } else {
                        classeDao.updateClasse(classe.getIdClasse(), classe);
                        flash(request, "Classe modifiée avec succès");
                    }
                }
                case "delete" -> {
                    classeDao.deleteClasse(parseId(request.getParameter("id")));
                    flash(request, "Classe supprimée avec succès");
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/classes");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès aux données", e);
        }
    }

    private Classe readClasse(HttpServletRequest request) {
        Classe classe = new Classe();
        String id = request.getParameter("id");
        if (id != null && !id.isBlank()) classe.setIdClasse(parseId(id));
        classe.setNomClasse(trim(request.getParameter("nomClasse")));
        classe.setNiveau(trim(request.getParameter("niveau")));
        classe.setAnneeScolaire(trim(request.getParameter("anneeScolaire")));
        String idFiliere = request.getParameter("idFiliere");
        classe.setIdFiliere(idFiliere == null || idFiliere.isBlank() ? 0 : parseId(idFiliere));
        return classe;
    }

    private String validate(Classe classe, List<Filiere> filieres) {
        if (classe.getNomClasse().isEmpty()) return "Le nom de la classe est obligatoire.";
        if (classe.getNomClasse().length() > 255) return "Le nom de la classe ne peut pas dépasser 255 caractères.";
        if (classe.getNiveau().isEmpty()) return "Le niveau est obligatoire.";
        if (classe.getNiveau().length() > 100) return "Le niveau ne peut pas dépasser 100 caractères.";
        if (!classe.getAnneeScolaire().matches("\\d{4}-\\d{4}"))
            return "L'année scolaire doit respecter le format AAAA-AAAA.";
        if (filieres.stream().noneMatch(f -> f.getIdFiliere() == classe.getIdFiliere()))
            return "Veuillez sélectionner une filière valide.";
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

    private void flash(HttpServletRequest request, String message) {
        request.getSession().setAttribute("message", message);
    }
}
