<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Détail du compte - MicroBank Manager</title>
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
        <h1 class="h3">Détail du compte</h1>
        <a href="${pageContext.request.contextPath}/accounts" class="btn btn-secondary">Retour</a>
    </div>

    <div class="card shadow-sm mb-4">
        <div class="card-header">Informations du compte</div>
        <div class="card-body">
            <div class="row g-3">
                <div class="col-md-4"><strong>Numéro :</strong> <c:out value="${account.accountNumber}"/></div>
                <div class="col-md-4"><strong>Type :</strong> <c:out value="${account.type}"/></div>
                <div class="col-md-4"><strong>Solde :</strong> <c:out value="${account.balance}"/> FCFA</div>
                <div class="col-md-4"><strong>Titulaire :</strong> <c:out value="${account.client.firstName}"/> <c:out value="${account.client.lastName}"/></div>
                <div class="col-md-4"><strong>Date d’ouverture :</strong> <c:out value="${account.openingDate}"/></div>
                <div class="col-md-4"><strong>Statut :</strong> <c:out value="${account.status}"/></div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm">
        <div class="card-header">Dernières opérations</div>
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-striped align-middle mb-0">
                    <thead class="table-dark">
                    <tr>
                        <th>Date</th>
                        <th>Référence</th>
                        <th>Type</th>
                        <th>Montant</th>
                        <th>Solde après opération</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:choose>
                        <c:when test="${empty account.operations}">
                            <tr><td colspan="5" class="text-center">Aucune opération.</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="operation" items="${account.operations}">
                                <tr>
                                    <td><c:out value="${operation.operationDate}"/></td>
                                    <td><c:out value="${operation.reference}"/></td>
                                    <td><c:out value="${operation.type}"/></td>
                                    <td><c:out value="${operation.amount}"/> FCFA</td>
                                    <td><c:out value="${operation.balanceAfter}"/> FCFA</td>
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
