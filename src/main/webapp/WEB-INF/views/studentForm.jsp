<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${mode == 'update' ? 'Modifier' : 'Ajouter'} un étudiant</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="_navigation.jspf" %>

<div class="container" style="max-width: 560px;">
    <div class="card shadow-sm">
        <div class="card-body p-4">
            <h1 class="h4 mb-4">${mode == 'update' ? 'Modifier' : 'Ajouter'} un étudiant</h1>

            <c:if test="${not empty error}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/students" method="post">
                <input type="hidden" name="action" value="${mode}">
                <c:if test="${mode == 'update'}">
                    <input type="hidden" name="id" value="${student.id}">
                </c:if>

                <div class="mb-3">
                    <label for="firstName" class="form-label">Prénom</label>
                    <input type="text" class="form-control" id="firstName"
                           name="firstNameStudent" required
                           value="<c:out value='${student.firstNameStudent}'/>">
                </div>

                <div class="mb-3">
                    <label for="lastName" class="form-label">Nom</label>
                    <input type="text" class="form-control" id="lastName"
                           name="lastNameStudent" required
                           value="<c:out value='${student.lastNameStudent}'/>">
                </div>

                <div class="mb-4">
                    <label for="dateBirth" class="form-label">Date de naissance</label>
                    <input type="date" class="form-control" id="dateBirth"
                           name="dateBirthStudent" required
                           value="<fmt:formatDate value='${student.dateBirthStudent}' pattern='yyyy-MM-dd'/>">
                </div>

                <div class="mb-4">
                    <label for="idClasse" class="form-label">Classe</label>
                    <select class="form-select" id="idClasse" name="idClasse">
                        <option value="">Aucune classe</option>
                        <c:forEach var="classe" items="${classes}">
                            <option value="${classe.idClasse}"
                                ${student.idClasse == classe.idClasse ? 'selected' : ''}>
                                <c:out value="${classe.nomClasse}"/> -
                                <c:out value="${classe.nomFiliere}" default="Filière inconnue"/>
                            </option>
                        </c:forEach>
                    </select>
                    <c:if test="${empty classes}">
                        <div class="form-text">Aucune classe disponible. Créez d'abord une classe.</div>
                    </c:if>
                </div>

                <div class="d-flex justify-content-end gap-2">
                    <a class="btn btn-outline-secondary"
                       href="${pageContext.request.contextPath}/students">Annuler</a>
                    <button type="submit" class="btn btn-primary">Enregistrer</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>