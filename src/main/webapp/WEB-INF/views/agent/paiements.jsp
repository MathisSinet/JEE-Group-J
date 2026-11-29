<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Paiements" scope="request"/>
<c:set var="activeMenu" value="paiements" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<div class="ag-app">
    <%@ include file="/WEB-INF/views/layout/sidebar-agent.jspf" %>
    <main class="ag-main">
    <div class="d-flex justify-content-between align-items-start mb-4">
        <div>
            <h1 class="h3 fw-bold mb-1">Paiements</h1>
            <p class="text-secondary mb-0">Échéances et paiements enregistrés.</p>
        </div>
        <button class="btn btn-primary" type="button" data-bs-toggle="collapse" data-bs-target="#form-paiement">Enregistrer un paiement</button>
    </div>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger">
            <c:out value="${erreur}"/>
        </div>
    </c:if>
    <form id="form-paiement" class="ag-card mb-3 collapse" method="post" action="${ctx}/agent/paiements">
        <div class="row g-3 align-items-end">
            <div class="col-md-3">
                <label class="form-label" for="contratId">Contrat</label>
                <select class="form-select" id="contratId" name="contratId" required>
                    <option value="">Choisir</option>
                    <c:forEach var="ct" items="${contrats}">
                        <option value="${ct.id}">
                            <c:out value="${ct.contractNumber}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label" for="montant">Montant (€)</label>
                <input type="number" step="0.01" min="0.01" class="form-control" id="montant" name="montant" required>
            </div>
            <div class="col-md-2">
                <label class="form-label" for="datePaiement">Date</label>
                <input type="date" class="form-control" id="datePaiement" name="datePaiement" required>
            </div>
            <div class="col-md-3">
                <label class="form-label" for="mode">Mode de paiement</label>
                <select class="form-select" id="mode" name="mode">
                    <c:forEach var="m" items="${modesPaiement}">
                        <option value="${m.code}"><c:out value="${m}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-auto d-grid">
                <button class="btn btn-primary">Enregistrer</button>
            </div>
        </div>
    </form>
    <form class="ag-card mb-3" method="get" action="${ctx}/agent/paiements">
        <div class="row g-3 align-items-end">
            <div class="col-md-5">
                <label class="form-label">Recherche</label>
                <input type="text" name="q" value="${param.q}" class="form-control" placeholder="N° de contrat ou nom du client">
            </div>
            <div class="col-md-3">
                <label class="form-label">Statut</label>
                <select name="statut" class="form-select">
                    <option value="">Tous</option>
                    <option value="DONE" ${param.statut eq 'DONE' ? 'selected' : ''}>Effectué</option>
                    <option value="PENDING" ${param.statut eq 'PENDING' ? 'selected' : ''}>En attente</option>
                    <option value="LATE" ${param.statut eq 'LATE' ? 'selected' : ''}>En retard</option>
                </select>
            </div>
            <div class="col-md-auto d-grid">
                <button class="btn btn-dark">Rechercher</button>
            </div>
        </div>
    </form>
    <div class="ag-card">
        <div class="table-responsive">
            <table class="table align-middle mb-0">
                <thead>
                <tr class="text-secondary small">
                    <th>Contrat</th>
                    <th>Client</th>
                    <th>Montant</th>
                    <th>Échéance</th>
                    <th>Date de paiement</th>
                    <th>Mode</th>
                    <th>Statut</th>
                </tr>
                </thead>
                <tbody>
            <c:forEach var="p" items="${paiements}">
                <tr>
                    <td class="fw-bold">
                        <c:out value="${p.contract.contractNumber}"/>
                    </td>
                    <td>
                        <c:out value="${p.contract.user.firstname} ${p.contract.user.lastname}"/>
                    </td>
                    <td>
                        <c:out value="${p.amount}"/> €
                    </td>
                    <td>
                        <c:out value="${p.dueDate}"/>
                    </td>
                    <td>
                        <c:out value="${p.date}"/>
                    </td>
                    <td>
                        <c:out value="${p.method}"/>
                    </td>
                    <td>
                        <span class="ag-badge">
                            <c:out value="${p.status}"/>
                        </span>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty paiements}">
                <tr>
                    <td colspan="7" class="text-center text-secondary py-4">Aucun paiement trouvé.</td>
                </tr>
            </c:if>
            </tbody>
            </table>
        </div>
    </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
