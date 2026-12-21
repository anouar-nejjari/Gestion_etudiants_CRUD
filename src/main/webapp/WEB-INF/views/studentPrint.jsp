<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Liste des étudiants - Impression</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        @media print {
            .no-print { display: none !important; }
            body { background: white !important; }
            .container { max-width: none !important; }
            tr { break-inside: avoid; }
        }
    </style>
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3 no-print">
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/students">Retour</a>
        <button type="button" class="btn btn-primary" onclick="window.print()">Imprimer la liste</button>
    </div>

    <h1 class="h3">Liste des étudiants</h1>
    <c:if test="${not empty search}">
        <p>Recherche : <c:out value="${search}"/></p>
    </c:if>
    <p class="text-muted"><c:out value="${totalStudents}"/> étudiant(s)</p>

    <div class="table-responsive">
        <table class="table table-bordered table-sm">
            <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Date de naissance</th>
                <th>Classe</th>
                <th>Filière</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="student" items="${students}">
                <tr>
                    <td><c:out value="${student.id}"/></td>
                    <td><c:out value="${student.lastNameStudent}"/></td>
                    <td><c:out value="${student.firstNameStudent}"/></td>
                    <td><fmt:formatDate value="${student.dateBirthStudent}" pattern="dd/MM/yyyy"/></td>
                    <td><c:out value="${student.nomClasse}" default="Non affecté"/></td>
                    <td><c:out value="${student.nomFiliere}" default="Non affectée"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty students}">
                <tr>
                    <td colspan="6" class="text-center">Aucun étudiant trouvé.</td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>
