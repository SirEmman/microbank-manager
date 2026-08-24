<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Comptes - MicroBank Manager</title>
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
            <h1 class="h3 mb-1">Comptes</h1>
            <p class="text-muted mb-0">Gestion des comptes bancaires</p>
        </div>
        <a href="${pageContext.request.contextPath}/accounts/new"
           class="btn btn-primary">
            Ouvrir un compte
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

    <div class="card shadow-sm">
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle mb-0">
                    <thead class="table-dark">
                    <tr>
                        <th>Numéro</th>
                        <th>Client</th>
                        <th>Type</th>
                        <th>Solde</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty accounts}">
                            <tr>
                                <td colspan="6" class="text-center py-4">
                                    Aucun compte.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="account" items="${accounts}">
                                <tr>
                                    <td>
                                        <c:out value="${account.accountNumber}"/>
                                    </td>
                                    <td>
                                        <c:out value="${account.client.firstName}"/>
                                        <c:out value="${account.client.lastName}"/>
                                    </td>
                                    <td>
                                        <c:out value="${account.type}"/>
                                    </td>
                                    <td>
                                        <c:out value="${account.balance}"/> FCFA
                                    </td>
                                    <td>
                                        <span class="badge text-bg-success">
                                            <c:out value="${account.status}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/accounts/details?id=${account.id}"
                                           class="btn btn-sm btn-outline-info">
                                            Voir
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
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
