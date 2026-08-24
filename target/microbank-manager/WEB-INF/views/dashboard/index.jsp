<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Tableau de bord - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
            MicroBank Manager
        </a>
        <div class="text-white">
            <span class="me-3">
                Bonjour <c:out value="${sessionScope.currentUser.firstName}"/>
            </span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">
                Déconnexion
            </a>
        </div>
    </div>
</nav>

<main class="container py-4">
    <h1 class="h3 mb-4">Tableau de bord</h1>

    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <a href="${pageContext.request.contextPath}/clients"
               class="btn btn-outline-primary w-100 py-3">
                Gestion des clients
            </a>
        </div>
        <div class="col-md-4">
            <a href="${pageContext.request.contextPath}/accounts"
               class="btn btn-outline-success w-100 py-3">
                Gestion des comptes
            </a>
        </div>
        <div class="col-md-4">
            <a href="${pageContext.request.contextPath}/operations"
               class="btn btn-outline-warning w-100 py-3">
                Opérations bancaires
            </a>
        </div>
    </div>

    <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
        <div class="mt-3 mb-4">
            <a href="${pageContext.request.contextPath}/users"
               class="btn btn-outline-dark w-100 py-3">
                Gestion des utilisateurs
            </a>
        </div>
    </c:if>

    <div class="row g-3">
        <div class="col-md-3">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h6">Clients</h2>
                    <p class="display-6 mb-0">
                        <c:out value="${clientCount}"/>
                    </p>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h6">Comptes</h2>
                    <p class="display-6 mb-0">
                        <c:out value="${accountCount}"/>
                    </p>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h6">Opérations</h2>
                    <p class="display-6 mb-0">
                        <c:out value="${operationCount}"/>
                    </p>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h6">Solde total</h2>
                    <p class="display-6 mb-0">
                        <c:out value="${totalBalance}"/> FCFA
                    </p>
                </div>
            </div>
        </div>
    </div>

    <div class="alert alert-info mt-4">
        Les statistiques sont calculées automatiquement à partir des données enregistrées dans PostgreSQL.
    </div>
</main>

</body>
</html>
