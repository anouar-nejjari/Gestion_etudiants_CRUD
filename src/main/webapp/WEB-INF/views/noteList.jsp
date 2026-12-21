<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Notes</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container">
    <c:if test="${not empty message}">
        <div class="alert alert-${messageType == 'danger' ? 'danger' : 'success'}" role="alert"><c:out value="${message}"/></div>
    </c:if>
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">Notes</h1>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/notes?action=new">+ Ajouter une note</a>
    </div>
    <%@ include file="_listSearch.jspf" %>
    <div class="card shadow-sm"><div class="table-responsive">
        <table class="table table-striped table-hover align-middle mb-0">
            <thead class="table-dark"><tr><th>ID</th><th>Étudiant</th><th>Matière</th><th>Note / 20</th><th>Évaluation</th><th>Date</th><th class="text-end">Actions</th></tr></thead>
            <tbody>
            <c:forEach var="note" items="${notes}">
                <tr>
                    <td>${note.idNote}</td>
                    <td><c:out value="${note.studentName}"/></td>
                    <td><c:out value="${note.matiereName}"/></td>
                    <td><fmt:formatNumber value="${note.valeurNote}" minFractionDigits="0" maxFractionDigits="2"/></td>
                    <td><c:out value="${note.typeEvaluation}"/></td>
                    <td><fmt:formatDate value="${note.dateEvaluation}" pattern="dd/MM/yyyy"/></td>
                    <td class="text-end text-nowrap">
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/notes?action=edit&id=${note.idNote}">Modifier</a>
                        <form action="${pageContext.request.contextPath}/notes" method="post" class="d-inline" onsubmit="return confirm('Supprimer cette note ?');">
                            <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${note.idNote}">
                            <button type="submit" class="btn btn-sm btn-outline-danger">Supprimer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty notes}"><tr><td colspan="7" class="text-center text-muted py-4">Aucune note trouvée.</td></tr></c:if>
            </tbody>
        </table>
    </div></div>
    <%@ include file="_pagination.jspf" %>
</main>
</body>
</html>
