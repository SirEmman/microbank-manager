<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ouvrir un compte - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">MicroBank Manager</a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">Déconnexion</a>
    </div>
</nav>

<main class="container">
    <div class="card shadow-sm mx-auto" style="max-width: 650px;">
        <div class="card-body p-4">
            <h1 class="h3 mb-4">Ouvrir un compte</h1>

            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}"/></div>
            </c:if>

            <c:if test="${empty clients}">
                <div class="alert alert-warning">
                    Crée d’abord un client avant d’ouvrir un compte.
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/accounts">
                <div class="mb-3">
                    <label for="clientId" class="form-label">Client *</label>
                    <select id="clientId" name="clientId" class="form-select" required>
                        <option value="">Choisir un client</option>
                        <c:forEach var="client" items="${clients}">
                            <option value="${client.id}">
                                <c:out value="${client.firstName}"/> <c:out value="${client.lastName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="type" class="form-label">Type de compte *</label>
                    <select id="type" name="type" class="form-select" required>
                        <option value="COURANT">Compte courant</option>
                        <option value="EPARGNE">Compte épargne</option>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="initialDeposit" class="form-label">Dépôt initial</label>
                    <input type="number" id="initialDeposit" name="initialDeposit"
                           class="form-control" min="0" step="0.01" value="0" required>
                </div>

                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/accounts" class="btn btn-secondary">Annuler</a>
                    <button type="submit" class="btn btn-primary">Créer le compte</button>
                </div>
            </form>
        </div>
    </div>
</main>
</body>
</html>
