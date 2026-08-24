<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Modifier un client - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/clients">MicroBank Manager</a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">Déconnexion</a>
    </div>
</nav>

<main class="container">
    <div class="card shadow-sm mx-auto" style="max-width: 720px;">
        <div class="card-body p-4">
            <h1 class="h3 mb-4">Modifier le client</h1>

            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}"/></div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/clients/update">
                <input type="hidden" name="id" value="${client.id}">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label class="form-label">Prénom *</label>
                        <input type="text" name="firstName" class="form-control"
                               value="<c:out value='${client.firstName}'/>" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Nom *</label>
                        <input type="text" name="lastName" class="form-control"
                               value="<c:out value='${client.lastName}'/>" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Date de naissance *</label>
                        <input type="date" name="birthDate" class="form-control"
                               value="${client.birthDate}" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Téléphone *</label>
                        <input type="tel" name="phone" class="form-control"
                               value="<c:out value='${client.phone}'/>" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Email</label>
                        <input type="email" name="email" class="form-control"
                               value="<c:out value='${client.email}'/>" >
                    </div>
                    <div class="col-md-6">
                        <label class="form-label">Numéro de pièce *</label>
                        <input type="text" name="identityNumber" class="form-control"
                               value="<c:out value='${client.identityNumber}'/>" required>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Adresse</label>
                        <textarea name="address" class="form-control" rows="3"><c:out value="${client.address}"/></textarea>
                    </div>
                </div>
                <div class="d-flex gap-2 mt-4">
                    <a href="${pageContext.request.contextPath}/clients" class="btn btn-secondary">Annuler</a>
                    <button type="submit" class="btn btn-primary">Enregistrer les modifications</button>
                </div>
            </form>
        </div>
    </div>
</main>
</body>
</html>
