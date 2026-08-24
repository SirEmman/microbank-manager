<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Clients - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
            MicroBank Manager
        </a>
        <div>
            <a href="${pageContext.request.contextPath}/dashboard"
               class="btn btn-outline-light btn-sm me-2">
                Tableau de bord
            </a>
            <a href="${pageContext.request.contextPath}/logout"
               class="btn btn-light btn-sm">
                Déconnexion
            </a>
        </div>
    </div>
</nav>

<main class="container pb-5">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h1 class="h3 mb-1">Clients</h1>
            <p class="text-muted mb-0">Gestion des clients de MicroBank</p>
        </div>
        <a href="${pageContext.request.contextPath}/clients/new"
           class="btn btn-primary">
            Nouveau client
        </a>
    </div>

    <c:if test="${not empty success}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${success}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <c:out value="${error}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="card shadow-sm mb-4">
        <div class="card-body">
            <form method="get"
                  action="${pageContext.request.contextPath}/clients"
                  class="row g-2 align-items-end">

                <div class="col-md-7">
                    <label for="search" class="form-label">Rechercher un client</label>
                    <input type="search"
                           id="search"
                           name="search"
                           value="<c:out value='${search}'/>"
                           class="form-control"
                           placeholder="Nom, prénom, téléphone ou numéro de pièce">
                </div>

                <div class="col-md-3">
                    <label for="size" class="form-label">Clients par page</label>
                    <select id="size" name="size" class="form-select">
                        <option value="5" ${pageSize == 5 ? 'selected' : ''}>5</option>
                        <option value="10" ${pageSize == 10 ? 'selected' : ''}>10</option>
                        <option value="20" ${pageSize == 20 ? 'selected' : ''}>20</option>
                        <option value="50" ${pageSize == 50 ? 'selected' : ''}>50</option>
                    </select>
                </div>

                <div class="col-md-2">
                    <button type="submit" class="btn btn-outline-primary w-100">
                        Rechercher
                    </button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle mb-0">
                    <thead class="table-dark">
                    <tr>
                        <th>N°</th>
                        <th>Nom</th>
                        <th>Prénom</th>
                        <th>Téléphone</th>
                        <th>Email</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty clients}">
                            <tr>
                                <td colspan="7" class="text-center py-4">
                                    Aucun client trouvé.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="client" items="${clients}" varStatus="loop">
                                <tr>
                                    <td>${currentPage * pageSize + loop.index + 1}</td>
                                    <td><c:out value="${client.lastName}"/></td>
                                    <td><c:out value="${client.firstName}"/></td>
                                    <td><c:out value="${client.phone}"/></td>
                                    <td><c:out value="${client.email}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${client.status == 'ACTIVE'}">
                                                <span class="badge text-bg-success">
                                                    <c:out value="${client.status}"/>
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge text-bg-secondary">
                                                    <c:out value="${client.status}"/>
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-nowrap">
                                        <a href="${pageContext.request.contextPath}/clients/details?id=${client.id}"
                                           class="btn btn-sm btn-outline-info">
                                            Voir
                                        </a>
                                        <a href="${pageContext.request.contextPath}/clients/edit?id=${client.id}"
                                           class="btn btn-sm btn-outline-primary">
                                            Modifier
                                        </a>
                                        <a href="${pageContext.request.contextPath}/clients/delete?id=${client.id}"
                                           class="btn btn-sm btn-outline-danger"
                                           onclick="return confirm('Voulez-vous vraiment supprimer ce client ?' );">
                                            Supprimer
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="mt-4" aria-label="Pagination des clients">
            <ul class="pagination justify-content-center">
                <li class="page-item ${currentPage == 0 ? 'disabled' : ''}">
                    <c:choose>
                        <c:when test="${currentPage == 0}">
                            <span class="page-link">Précédent</span>
                        </c:when>
                        <c:otherwise>
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/clients?page=${currentPage - 1}&size=${pageSize}&search=${search}">
                                Précédent
                            </a>
                        </c:otherwise>
                    </c:choose>
                </li>

                <c:forEach begin="0" end="${totalPages - 1}" var="pageNumber">
                    <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                        <a class="page-link"
                           href="${pageContext.request.contextPath}/clients?page=${pageNumber}&size=${pageSize}&search=${search}">
                            ${pageNumber + 1}
                        </a>
                    </li>
                </c:forEach>

                <li class="page-item ${currentPage == totalPages - 1 ? 'disabled' : ''}">
                    <c:choose>
                        <c:when test="${currentPage == totalPages - 1}">
                            <span class="page-link">Suivant</span>
                        </c:when>
                        <c:otherwise>
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/clients?page=${currentPage + 1}&size=${pageSize}&search=${search}">
                                Suivant
                            </a>
                        </c:otherwise>
                    </c:choose>
                </li>
            </ul>
        </nav>
    </c:if>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
