<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} une matière</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container" style="max-width: 640px;">
    <div class="card shadow-sm"><div class="card-body p-4">
        <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} une matière</h1>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
        <form action="${pageContext.request.contextPath}/matieres" method="post">
            <input type="hidden" name="action" value="${mode}">
            <c:if test="${mode == 'update'}"><input type="hidden" name="id" value="${matiere.idMatiere}"></c:if>
            <div class="mb-3"><label for="code" class="form-label">Code</label>
                <input type="number" class="form-control" id="code" name="codeMatiere" min="1" required value="${matiere.codeMatiere > 0 ? matiere.codeMatiere : ''}"></div>
            <div class="mb-3"><label for="name" class="form-label">Nom</label>
                <input class="form-control" id="name" name="nameMatiere" maxlength="255" required value="<c:out value='${matiere.nameMatiere}'/>"></div>
            <div class="mb-3"><label for="coefficient" class="form-label">Coefficient</label>
                <input type="number" class="form-control" id="coefficient" name="coefficientMatiere" min="1" required value="${matiere.coefficientMatiere > 0 ? matiere.coefficientMatiere : ''}"></div>
            <div class="mb-4"><label for="volume" class="form-label">Volume horaire</label>
                <input type="number" class="form-control" id="volume" name="volumeHoraireMatiere" min="0.01" step="any" required value="${matiere.volumeHoraireMatiere > 0 ? matiere.volumeHoraireMatiere : ''}"></div>
            <div class="d-flex justify-content-end gap-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/matieres">Annuler</a>
                <button class="btn btn-primary" type="submit">Enregistrer</button>
            </div>
        </form>
    </div></div>
</main>
</body>
</html>
