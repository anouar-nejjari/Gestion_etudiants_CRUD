<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} une note</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container" style="max-width: 640px;">
    <div class="card shadow-sm"><div class="card-body p-4">
        <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} une note</h1>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
        <c:if test="${empty students or empty matieres}">
            <div class="alert alert-warning" role="alert">Ajoutez au moins un étudiant et une matière avant de créer une note.</div>
        </c:if>
        <form action="${pageContext.request.contextPath}/notes" method="post">
            <input type="hidden" name="action" value="${mode}">
            <c:if test="${mode == 'update'}"><input type="hidden" name="id" value="${note.idNote}"></c:if>
            <div class="mb-3"><label for="student" class="form-label">Étudiant</label>
                <select class="form-select" id="student" name="idStudent" required>
                    <option value="">Choisir un étudiant</option>
                    <c:forEach var="student" items="${students}">
                        <option value="${student.id}" ${note.idStudent == student.id ? 'selected' : ''}><c:out value="${student.firstNameStudent}"/> <c:out value="${student.lastNameStudent}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="mb-3"><label for="matiere" class="form-label">Matière</label>
                <select class="form-select" id="matiere" name="idMatiere" required>
                    <option value="">Choisir une matière</option>
                    <c:forEach var="matiere" items="${matieres}">
                        <option value="${matiere.idMatiere}" ${note.idMatiere == matiere.idMatiere ? 'selected' : ''}><c:out value="${matiere.nameMatiere}"/> (code ${matiere.codeMatiere})</option>
                    </c:forEach>
                </select>
            </div>
            <div class="mb-3"><label for="valeur" class="form-label">Note sur 20</label>
                <input type="number" class="form-control" id="valeur" name="valeurNote" min="0" max="20" step="0.01" required value="${note.valeurNote}"></div>
            <div class="mb-3"><label for="type" class="form-label">Type d'évaluation</label>
                <input class="form-control" id="type" name="typeEvaluation" maxlength="50" required value="<c:out value='${note.typeEvaluation}'/>"></div>
            <div class="mb-4"><label for="date" class="form-label">Date d'évaluation</label>
                <input type="date" class="form-control" id="date" name="dateEvaluation" required value="<fmt:formatDate value='${note.dateEvaluation}' pattern='yyyy-MM-dd'/>"></div>
            <div class="d-flex justify-content-end gap-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/notes">Annuler</a>
                <button class="btn btn-primary" type="submit" ${empty students or empty matieres ? 'disabled' : ''}>Enregistrer</button>
            </div>
        </form>
    </div></div>
</main>
</body>
</html>
