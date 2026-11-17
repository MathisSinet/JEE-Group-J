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
                <p class="text-secondary mb-0">Enregistrer un paiement, suivre les échéances et l'historique.</p>
            </div>
            <button class="btn btn-primary" type="button" data-bs-toggle="collapse" data-bs-target="#form-paiement">
                Enregistrer un paiement
            </button>
        </div>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger"><c:out value="${erreur}"/></div>
        </c:if>

        <form id="form-paiement" class="ag-card mb-3 collapse" method="post" action="${ctx}/agent/paiements">
            <div class="row g-3 align-items-end">
                <div class="col-md-3">
                    <label class="form-label fw-semibold small" for="contratId">Contrat</label>
                    <select class="form-select" id="contratId" name="contratId" required>
                        <option value="">Choisir</option>
                        <c:forEach var="ct" items="${contrats}">
                            <option value="${ct.id}"><c:out value="${ct.number}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label fw-semibold small" for="montant">Montant (€)</label>
                    <input type="number" step="0.01" min="0.01" class="form-control" id="montant" name="montant" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label fw-semibold small" for="datePaiement">Date</label>
                    <input type="date" class="form-control" id="datePaiement" name="datePaiement" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small" for="mode">Mode de paiement</label>
                    <select class="form-select" id="mode" name="mode">
                        <option>CARTE</option><option>VIREMENT</option><option>PRELEVEMENT</option><option>CHEQUE</option>
                    </select>
                </div>
                <div class="col-md-auto d-grid">
                    <button class="btn btn-primary" type="submit">Enregistrer</button>
                </div>
            </div>
        </form>

        <form class="ag-card mb-3" method="get" action="${ctx}/agent/paiements">
            <div class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label class="form-label fw-semibold small">Recherche</label>
                    <input type="text" name="q" class="form-control" placeholder="N° de contrat ou nom du client">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Statut</label>
                    <select name="statut" class="form-select">
                        <option value="">Tous</option>
                        <option>PAYE</option><option>EN_ATTENTE</option>
                    </select>
                </div>
                <div class="col-md-auto d-grid">
                    <button class="btn btn-dark" type="submit">Rechercher</button>
                </div>
            </div>
        </form>

        <div class="ag-card">
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead>
                        <tr class="text-secondary small">
                            <th>Contrat</th><th>Client</th><th>Montant</th><th>Échéance</th>
                            <th>Date de paiement</th><th>Mode</th><th>Statut</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td class="fw-bold">CT-2026-0142</td><td>Camille Martin</td><td>84,50 €</td>
                            <td>15/11/2026</td><td>14/11/2026</td><td>PRELEVEMENT</td>
                            <td><span class="ag-badge ag-badge-actif">PAYE</span></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">CT-2026-0142</td><td>Camille Martin</td><td>84,50 €</td>
                            <td>15/12/2026</td><td>—</td><td>PRELEVEMENT</td>
                            <td><span class="ag-badge ag-badge-en_attente">EN_ATTENTE</span></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">CT-2026-0188</td><td>Léo Bernard</td><td>210,00 €</td>
                            <td>01/12/2026</td><td>—</td><td>VIREMENT</td>
                            <td><span class="ag-badge ag-badge-en_attente">EN_ATTENTE</span></td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>