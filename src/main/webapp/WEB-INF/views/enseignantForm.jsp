<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} un enseignant</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container" style="max-width: 640px;">
    <div class="card shadow-sm"><div class="card-body p-4">
        <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} un enseignant</h1>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
        <form action="${pageContext.request.contextPath}/enseignants" method="post">
            <input type="hidden" name="action" value="${mode}">
            <c:if test="${mode == 'update'}"><input type="hidden" name="id" value="${enseignant.id}"></c:if>
            <div class="mb-3"><label for="lastName" class="form-label">Nom</label>
                <input class="form-control" id="lastName" name="lastNameEnseignant" maxlength="50" required value="<c:out value='${enseignant.lastNameEnseignant}'/>"></div>
            <div class="mb-3"><label for="firstName" class="form-label">Prénom</label>
                <input class="form-control" id="firstName" name="firstNameEnseignant" maxlength="50" required value="<c:out value='${enseignant.firstNameEnseignant}'/>"></div>
            <div class="mb-3"><label for="email" class="form-label">E-mail</label>
                <input type="email" class="form-control" id="email" name="email" maxlength="100" required value="<c:out value='${enseignant.email}'/>"></div>
            <div class="mb-3"><label for="specialite" class="form-label">Spécialité</label>
                <input class="form-control" id="specialite" name="specialite" maxlength="100" required value="<c:out value='${enseignant.specialite}'/>"></div>
            <div class="mb-4"><label for="idFiliere" class="form-label">Filière (facultative)</label>
                <select class="form-select" id="idFiliere" name="idFiliere">
                    <option value="">Aucune</option>
                    <c:forEach var="filiere" items="${filieres}">
                        <option value="${filiere.idFiliere}" ${enseignant.idFiliere == filiere.idFiliere ? 'selected' : ''}><c:out value="${filiere.codeFiliere}"/> — <c:out value="${filiere.nomFiliere}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="d-flex justify-content-end gap-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/enseignants">Annuler</a>
                <button class="btn btn-primary" type="submit">Enregistrer</button>
            </div>
        </form>
    </div></div>
</main>
</body>
</html>
