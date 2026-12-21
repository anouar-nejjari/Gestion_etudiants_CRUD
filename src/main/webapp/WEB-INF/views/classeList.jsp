<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Gestion des classes</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container">
    <c:if test="${not empty message}">
        <div class="alert alert-success" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">Liste des classes</h1>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/classes?action=new">+ Ajouter une classe</a>
    </div>
    <%@ include file="_listSearch.jspf" %>
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-striped table-hover align-middle mb-0">
                <thead class="table-dark">
                <tr><th>ID</th><th>Classe</th><th>Niveau</th><th>Année scolaire</th><th>Filière</th><th class="text-end">Actions</th></tr>
                </thead>
                <tbody>
                <c:forEach var="classe" items="${classes}">
                    <tr>
                        <td>${classe.idClasse}</td>
                        <td><c:out value="${classe.nomClasse}"/></td>
                        <td><c:out value="${classe.niveau}"/></td>
                        <td><c:out value="${classe.anneeScolaire}"/></td>
                        <td><c:out value="${classe.nomFiliere}"/></td>
                        <td class="text-end">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/classes?action=edit&id=${classe.idClasse}">Modifier</a>
                            <form action="${pageContext.request.contextPath}/classes" method="post" class="d-inline"
                                  onsubmit="return confirm('Supprimer cette classe ?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${classe.idClasse}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Supprimer</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty classes}">
                    <tr><td colspan="6" class="text-center text-muted py-4">Aucune classe trouvée.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
    <%@ include file="_pagination.jspf" %>
</main>
</body>
</html>
