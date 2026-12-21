<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} une filière</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container" style="max-width: 640px;">
    <div class="card shadow-sm"><div class="card-body p-4">
        <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} une filière</h1>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
        <form action="${pageContext.request.contextPath}/filieres" method="post">
            <input type="hidden" name="action" value="${mode}">
            <c:if test="${mode == 'update'}"><input type="hidden" name="id" value="${filiere.idFiliere}"></c:if>
            <div class="mb-3"><label for="code" class="form-label">Code</label>
                <input class="form-control" id="code" name="codeFiliere" maxlength="20" required value="<c:out value='${filiere.codeFiliere}'/>"></div>
            <div class="mb-3"><label for="name" class="form-label">Nom</label>
                <input class="form-control" id="name" name="nomFiliere" maxlength="100" required value="<c:out value='${filiere.nomFiliere}'/>"></div>
            <div class="mb-4"><label for="description" class="form-label">Description</label>
                <textarea class="form-control" id="description" name="description" rows="4"><c:out value="${filiere.description}"/></textarea></div>
            <div class="d-flex justify-content-end gap-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/filieres">Annuler</a>
                <button class="btn btn-primary" type="submit">Enregistrer</button>
            </div>
        </form>
    </div></div>
</main>
</body>
</html>
