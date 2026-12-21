<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Gestion des étudiants</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<%@ include file="_navigation.jspf" %>

<div class="container">

    <c:if test="${not empty message}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${message}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Fermer"></button>
        </div>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h2 class="h4 mb-0">Liste des étudiants</h2>
        <div class="d-flex gap-2">
            <c:url var="printUrl" value="/students">
                <c:param name="action" value="print"/>
                <c:param name="q" value="${search}"/>
            </c:url>
            <c:url var="pdfUrl" value="/students">
                <c:param name="action" value="pdf"/>
                <c:param name="q" value="${search}"/>
            </c:url>
            <a class="btn btn-outline-secondary" href="${printUrl}">Imprimer</a>
            <a class="btn btn-outline-danger" href="${pdfUrl}">Télécharger PDF</a>
            <a class="btn btn-primary"
               href="${pageContext.request.contextPath}/students?action=new">+ Ajouter un étudiant</a>
        </div>
    </div>

    <form action="${pageContext.request.contextPath}/students" method="get" class="row g-2 mb-3">
        <div class="col-sm-8 col-md-6">
            <label for="search" class="visually-hidden">Rechercher un étudiant</label>
            <input type="search" class="form-control" id="search" name="q"
                   placeholder="Nom, prénom, classe ou filière"
                   value="<c:out value='${search}'/>">
        </div>
        <div class="col-auto">
            <button type="submit" class="btn btn-outline-primary">Rechercher</button>
            <c:if test="${not empty search}">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/students">Effacer</a>
            </c:if>
        </div>
        <div class="col-12 text-muted small">
            <c:out value="${totalStudents}"/> étudiant(s) trouvé(s)
        </div>
    </form>

    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-striped table-hover align-middle mb-0">
                <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Nom</th>
                    <th>Prénom</th>
                    <th>Date de naissance</th>
                    <th>Classe</th>
                    <th>Filière</th>
                    <th class="text-end">Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="student" items="${students}">
                    <tr>
                        <td>${student.id}</td>
                        <td><c:out value="${student.lastNameStudent}"/></td>
                        <td><c:out value="${student.firstNameStudent}"/></td>
                        <td><fmt:formatDate value="${student.dateBirthStudent}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${student.nomClasse}" default="Non affecté"/></td>
                        <td><c:out value="${student.nomFiliere}" default="Non affectée"/></td>
                        <td class="text-end">
                            <a class="btn btn-sm btn-outline-primary"
                               href="${pageContext.request.contextPath}/students?action=edit&id=${student.id}">Modifier</a>

                            <form action="${pageContext.request.contextPath}/students" method="post"
                                  class="d-inline"
                                  onsubmit="return confirm('Supprimer cet étudiant ?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${student.id}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Supprimer</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty students}">
                    <tr>
                        <td colspan="7" class="text-center text-muted py-4">Aucun étudiant trouvé.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="mt-3" aria-label="Pagination des étudiants">
            <ul class="pagination justify-content-center">
                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                    <c:choose>
                        <c:when test="${currentPage == 1}">
                            <span class="page-link">Précédent</span>
                        </c:when>
                        <c:otherwise>
                            <c:url var="previousPageUrl" value="/students">
                                <c:param name="q" value="${search}"/>
                                <c:param name="page" value="${currentPage - 1}"/>
                            </c:url>
                            <a class="page-link" href="${previousPageUrl}" aria-label="Page précédente">Précédent</a>
                        </c:otherwise>
                    </c:choose>
                </li>
                <c:forEach begin="${firstPage}" end="${lastPage}" var="pageNumber">
                    <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                        <c:url var="pageUrl" value="/students">
                            <c:param name="q" value="${search}"/>
                            <c:param name="page" value="${pageNumber}"/>
                        </c:url>
                        <a class="page-link" href="${pageUrl}"><c:out value="${pageNumber}"/></a>
                    </li>
                </c:forEach>
                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                    <c:choose>
                        <c:when test="${currentPage == totalPages}">
                            <span class="page-link">Suivant</span>
                        </c:when>
                        <c:otherwise>
                            <c:url var="nextPageUrl" value="/students">
                                <c:param name="q" value="${search}"/>
                                <c:param name="page" value="${currentPage + 1}"/>
                            </c:url>
                            <a class="page-link" href="${nextPageUrl}" aria-label="Page suivante">Suivant</a>
                        </c:otherwise>
                    </c:choose>
                </li>
            </ul>
        </nav>
    </c:if>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>