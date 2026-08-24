<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Détail client - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">MicroBank Manager</a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">Déconnexion</a>
    </div>
</nav>

<main class="container pb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h1 class="h3">Détail du client</h1>
        <div>
            <a href="${pageContext.request.contextPath}/clients/edit?id=${client.id}"
               class="btn btn-primary">Modifier</a>
            <a href="${pageContext.request.contextPath}/clients"
               class="btn btn-secondary">Retour</a>
        </div>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header">Informations personnelles</div>
        <div class="card-body">
            <div class="row g-3">
                <div class="col-md-6"><strong>Nom :</strong> <c:out value="${client.lastName}"/></div>
                <div class="col-md-6"><strong>Prénom :</strong> <c:out value="${client.firstName}"/></div>
                <div class="col-md-6"><strong>Date de naissance :</strong> <c:out value="${client.birthDate}"/></div>
                <div class="col-md-6"><strong>Téléphone :</strong> <c:out value="${client.phone}"/></div>
                <div class="col-md-6"><strong>Email :</strong> <c:out value="${client.email}"/></div>
                <div class="col-md-6"><strong>Numéro de pièce :</strong> <c:out value="${client.identityNumber}"/></div>
                <div class="col-md-6"><strong>Date de création :</strong> <c:out value="${client.creationDate}"/></div>
                <div class="col-md-6"><strong>Statut :</strong> <c:out value="${client.status}"/></div>
                <div class="col-12"><strong>Adresse :</strong> <c:out value="${client.address}"/></div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header">Comptes du client</div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-striped align-middle mb-0">
                    <thead class="table-dark">
                    <tr>
                        <th>Numéro</th>
                        <th>Type</th>
                        <th>Solde</th>
                        <th>Date d’ouverture</th>
                        <th>Statut</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty client.accounts}">
                            <tr><td colspan="5" class="text-center">Aucun compte.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="account" items="${client.accounts}">
                                <tr>
                                    <td><c:out value="${account.accountNumber}"/></td>
                                    <td><c:out value="${account.type}"/></td>
                                    <td><c:out value="${account.balance}"/> FCFA</td>
                                    <td><c:out value="${account.openingDate}"/></td>
                                    <td><c:out value="${account.status}"/></td>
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
</body>
</html>
