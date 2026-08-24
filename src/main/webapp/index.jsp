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
<body>
<nav class="navbar navbar-dark bg-primary">
    <div class="container">
        <span class="navbar-brand">MicroBank Manager</span>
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

    <div class="row g-3">
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h2 class="h6">Clients</h2>
                    <p class="display-6 mb-0">0</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h2 class="h6">Comptes</h2>
                    <p class="display-6 mb-0">0</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-body">
                    <h2 class="h6">Opérations du jour</h2>
                    <p class="display-6 mb-0">0</p>
                </div>
            </div>
        </div>
    </div>

    <div class="alert alert-info mt-4">
        Le tableau de bord sera alimenté lorsque les entités Client, Account et Operation seront créées.
    </div>
</main>
</body>
</html>
