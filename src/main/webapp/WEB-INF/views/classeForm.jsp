<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} une classe</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<%@ include file="_navigation.jspf" %>
<main class="container" style="max-width: 560px;">
    <div class="card shadow-sm">
        <div class="card-body p-4">
            <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} une classe</h1>
            <c:if test="${not empty error}">
                <div class="alert alert-danger" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <form action="${pageContext.request.contextPath}/classes" method="post">
                <input type="hidden" name="action" value="${mode}">
                <c:if test="${mode == 'update'}">
                    <input type="hidden" name="id" value="${classe.idClasse}">
                </c:if>
                <div class="mb-3">
                    <label for="nomClasse" class="form-label">Nom de la classe</label>
                    <input type="text" class="form-control" id="nomClasse" name="nomClasse"
                           maxlength="255" required value="<c:out value='${classe.nomClasse}'/>">
                </div>
                <div class="mb-3">
                    <label for="niveau" class="form-label">Niveau</label>
                    <input type="text" class="form-control" id="niveau" name="niveau"
                           maxlength="100" required value="<c:out value='${classe.niveau}'/>">
                </div>
                <div class="mb-3">
                    <label for="anneeScolaire" class="form-label">Année scolaire</label>
                    <input type="text" class="form-control" id="anneeScolaire" name="anneeScolaire"
                           pattern="[0-9]{4}-[0-9]{4}" maxlength="9" placeholder="2025-2026" required
                           value="<c:out value='${classe.anneeScolaire}'/>">
                </div>
                <div class="mb-4">
                    <label for="idFiliere" class="form-label">Filière</label>
                    <select class="form-select" id="idFiliere" name="idFiliere" required>
                        <option value="">Sélectionner une filière</option>
                        <c:forEach var="filiere" items="${filieres}">
                            <option value="${filiere.idFiliere}"
                                ${classe.idFiliere == filiere.idFiliere ? 'selected' : ''}>
                                <c:out value="${filiere.codeFiliere}"/> — <c:out value="${filiere.nomFiliere}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="d-flex justify-content-end gap-2">
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/classes">Annuler</a>
                    <button type="submit" class="btn btn-primary">Enregistrer</button>
                </div>
            </form>
        </div>
    </div>
</main>
</body>
</html>
