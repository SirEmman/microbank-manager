<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Opérations - MicroBank Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
            MicroBank Manager
        </a>
        <div>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-light btn-sm me-2">
                Tableau de bord
            </a>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-light btn-sm">
                Déconnexion
            </a>
        </div>
    </div>
</nav>

<main class="container pb-5">
    <h1 class="h3 mb-4">Opérations bancaires</h1>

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

    <div class="row g-4">
        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h5">Dépôt ou retrait</h2>
                    <form method="post" action="${pageContext.request.contextPath}/operations">
                        <div class="mb-3">
                            <label for="accountId" class="form-label">Compte</label>
                            <select id="accountId" name="accountId" class="form-select" required>
                                <option value="">Choisir un compte</option>
                                <c:forEach var="account" items="${accounts}">
                                    <option value="${account.id}">
                                        <c:out value="${account.accountNumber}"/> —
                                        <c:out value="${account.client.lastName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="operationAmount" class="form-label">Montant</label>
                            <input type="number" id="operationAmount" name="amount"
                                   class="form-control" min="0.01" step="0.01" required>
                        </div>

                        <div class="mb-3">
                            <label for="operationDescription" class="form-label">Description</label>
                            <input type="text" id="operationDescription" name="description" class="form-control">
                        </div>

                        <div class="d-flex gap-2">
                            <button type="submit" name="action" value="deposit" class="btn btn-success">
                                Dépôt
                            </button>
                            <button type="submit" name="action" value="withdraw" class="btn btn-warning">
                                Retrait
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h2 class="h5">Virement</h2>
                    <form method="post" action="${pageContext.request.contextPath}/operations">
                        <div class="mb-3">
                            <label for="sourceAccountId" class="form-label">Compte source</label>
                            <select id="sourceAccountId" name="sourceAccountId" class="form-select" required>
                                <option value="">Choisir le compte source</option>
                                <c:forEach var="account" items="${accounts}">
                                    <option value="${account.id}">
                                        <c:out value="${account.accountNumber}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="destinationAccountId" class="form-label">Compte destination</label>
                            <select id="destinationAccountId" name="destinationAccountId" class="form-select" required>
                                <option value="">Choisir le compte destination</option>
                                <c:forEach var="account" items="${accounts}">
                                    <option value="${account.id}">
                                        <c:out value="${account.accountNumber}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label for="transferAmount" class="form-label">Montant</label>
                            <input type="number" id="transferAmount" name="amount"
                                   class="form-control" min="0.01" step="0.01" required>
                        </div>

                        <div class="mb-3">
                            <label for="transferDescription" class="form-label">Description</label>
                            <input type="text" id="transferDescription" name="description" class="form-control">
                        </div>

                        <button type="submit" name="action" value="transfer" class="btn btn-primary">
                            Effectuer le virement
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="card shadow-sm mt-4">
        <div class="card-body">
            <h2 class="h5">Consulter l’historique d’un compte</h2>
            <form method="get" action="${pageContext.request.contextPath}/operations" class="row g-2 align-items-end">
                <div class="col-md-10">
                    <label for="historyAccountId" class="form-label">Compte</label>
                    <select id="historyAccountId" name="accountId" class="form-select" required>
                        <option value="">Choisir un compte</option>
                        <c:forEach var="account" items="${accounts}">
                            <option value="${account.id}" ${selectedAccountId == account.id ? 'selected' : ''}>
                                <c:out value="${account.accountNumber}"/> —
                                <c:out value="${account.client.lastName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-outline-primary w-100">
                        Afficher
                    </button>
                </div>
            </form>
        </div>
    </div>

    <c:if test="${not empty selectedAccountId}">
        <div class="card shadow-sm mt-4">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h2 class="h5 mb-0">Filtrer l’historique</h2>
                    <div>
                        <a href="${pageContext.request.contextPath}/operations/pdf?accountId=${selectedAccountId}"
                           class="btn btn-outline-danger btn-sm me-2">
                            Télécharger le relevé PDF
                        </a>
                        <a href="${pageContext.request.contextPath}/operations/csv?accountId=${selectedAccountId}&type=${selectedType}&from=${from}&to=${to}&minAmount=${minAmount}&maxAmount=${maxAmount}"
                           class="btn btn-outline-success btn-sm">
                            Exporter CSV
                        </a>
                    </div>
                </div>

                <form method="get" action="${pageContext.request.contextPath}/operations" class="row g-2 align-items-end">
                    <input type="hidden" name="accountId" value="${selectedAccountId}">

                    <div class="col-md-2">
                        <label for="type" class="form-label">Type</label>
                        <select id="type" name="type" class="form-select">
                            <option value="">Tous</option>
                            <option value="DEPOT" ${selectedType == 'DEPOT' ? 'selected' : ''}>Dépôt</option>
                            <option value="RETRAIT" ${selectedType == 'RETRAIT' ? 'selected' : ''}>Retrait</option>
                            <option value="VIREMENT_ENTRANT" ${selectedType == 'VIREMENT_ENTRANT' ? 'selected' : ''}>Virement entrant</option>
                            <option value="VIREMENT_SORTANT" ${selectedType == 'VIREMENT_SORTANT' ? 'selected' : ''}>Virement sortant</option>
                        </select>
                    </div>

                    <div class="col-md-2">
                        <label for="from" class="form-label">Du</label>
                        <input type="date" id="from" name="from" value="${from}" class="form-control">
                    </div>

                    <div class="col-md-2">
                        <label for="to" class="form-label">Au</label>
                        <input type="date" id="to" name="to" value="${to}" class="form-control">
                    </div>

                    <div class="col-md-2">
                        <label for="minAmount" class="form-label">Montant min.</label>
                        <input type="number" id="minAmount" name="minAmount" value="${minAmount}"
                               min="0" step="0.01" class="form-control">
                    </div>

                    <div class="col-md-2">
                        <label for="maxAmount" class="form-label">Montant max.</label>
                        <input type="number" id="maxAmount" name="maxAmount" value="${maxAmount}"
                               min="0" step="0.01" class="form-control">
                    </div>

                    <div class="col-md-2">
                        <button type="submit" class="btn btn-outline-primary w-100">
                            Filtrer
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <div class="card shadow-sm mt-4">
            <div class="card-body">
                <h2 class="h5">Historique du compte</h2>
                <div class="table-responsive">
                    <table class="table table-striped table-hover align-middle">
                        <thead class="table-dark">
                        <tr>
                            <th>Date</th>
                            <th>Référence</th>
                            <th>Type</th>
                            <th>Montant</th>
                            <th>Solde après</th>
                            <th>Description</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:choose>
                            <c:when test="${empty operations}">
                                <tr>
                                    <td colspan="6" class="text-center">Aucune opération trouvée.</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="operation" items="${operations}">
                                    <tr>
                                        <td><c:out value="${operation.operationDate}"/></td>
                                        <td><c:out value="${operation.reference}"/></td>
                                        <td><c:out value="${operation.type}"/></td>
                                        <td><c:out value="${operation.amount}"/> FCFA</td>
                                        <td><c:out value="${operation.balanceAfter}"/> FCFA</td>
                                        <td><c:out value="${operation.description}"/></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                        </tbody>
                    </table>
                </div>

                <c:if test="${totalPages > 1}">
                    <nav aria-label="Pagination de l’historique">
                        <ul class="pagination justify-content-center">
                            <li class="page-item ${currentPage == 0 ? 'disabled' : ''}">
                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/operations?accountId=${selectedAccountId}&page=${currentPage - 1}&type=${selectedType}&from=${from}&to=${to}&minAmount=${minAmount}&maxAmount=${maxAmount}">
                                    Précédent
                                </a>
                            </li>

                            <c:forEach begin="0" end="${totalPages - 1}" var="pageNumber">
                                <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/operations?accountId=${selectedAccountId}&page=${pageNumber}&type=${selectedType}&from=${from}&to=${to}&minAmount=${minAmount}&maxAmount=${maxAmount}">
                                        ${pageNumber + 1}
                                    </a>
                                </li>
                            </c:forEach>

                            <li class="page-item ${currentPage == totalPages - 1 ? 'disabled' : ''}">
                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/operations?accountId=${selectedAccountId}&page=${currentPage + 1}&type=${selectedType}&from=${from}&to=${to}&minAmount=${minAmount}&maxAmount=${maxAmount}">
                                    Suivant
                                </a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>
    </c:if>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
