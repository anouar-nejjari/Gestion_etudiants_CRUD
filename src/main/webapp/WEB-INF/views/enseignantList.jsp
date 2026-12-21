<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Enseignants</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container">
    <c:if test="${not empty message}">
        <div class="alert alert-${messageType == 'danger' ? 'danger' : 'success'}" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">Enseignants</h1>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/enseignants?action=new">+ Ajouter un enseignant</a>
    </div>
    <%@ include file="_listSearch.jspf" %>
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-striped table-hover align-middle mb-0">
                <thead class="table-dark"><tr><th>ID</th><th>Nom</th><th>Prénom</th><th>E-mail</th><th>Spécialité</th><th>Filière</th><th class="text-end">Actions</th></tr></thead>
                <tbody>
                <c:forEach var="enseignant" items="${enseignants}">
                    <tr>
                        <td>${enseignant.id}</td>
                        <td><c:out value="${enseignant.lastNameEnseignant}"/></td>
                        <td><c:out value="${enseignant.firstNameEnseignant}"/></td>
                        <td><c:out value="${enseignant.email}"/></td>
                        <td><c:out value="${enseignant.specialite}"/></td>
                        <td><c:out value="${enseignant.nomFiliere}"/></td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/enseignants?action=edit&id=${enseignant.id}">Modifier</a>
                            <form action="${pageContext.request.contextPath}/enseignants" method="post" class="d-inline" onsubmit="return confirm('Supprimer cet enseignant ?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${enseignant.id}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Supprimer</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty enseignants}"><tr><td colspan="7" class="text-center text-muted py-4">Aucun enseignant trouvé.</td></tr></c:if>
                </tbody>
            </table>
        </div>
    </div>
    <%@ include file="_pagination.jspf" %>
</main>
</body>
</html>
