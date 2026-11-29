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
    </div>
    <c:if test="${not empty message}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <c:out value="${message}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <c:out value="${erreur}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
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
                    <th class="text-end">Actions</th>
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
                        <span class="ag-badge ag-badge--${p.status}">
                            <c:out value="${p.status}"/>
                        </span>
                    </td>
                    <td class="text-end">
                        <c:if test="${p.status ne 'DONE'}">
                            <button type="button" class="btn btn-sm btn-outline-primary" data-bs-toggle="modal" data-bs-target="#modal-payment-${p.id}">
                                Enregistrer
                            </button>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty paiements}">
                <tr>
                    <td colspan="8" class="text-center text-secondary py-4">Aucun paiement trouvé.</td>
                </tr>
            </c:if>
            </tbody>
            </table>
        </div>
    </div>

    <c:forEach var="p" items="${paiements}">
        <c:if test="${p.status ne 'DONE'}">
            <div class="modal fade" id="modal-payment-${p.id}" tabindex="-1" aria-labelledby="modalLabel-${p.id}" aria-hidden="true">
                <div class="modal-dialog">
                    <div class="modal-content">
                        <form method="post" action="${ctx}/agent/paiements">
                            <input type="hidden" name="paymentId" value="${p.id}">
                            <div class="modal-header">
                                <h5 class="modal-title" id="modalLabel-${p.id}">Enregistrer le paiement</h5>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Fermer"></button>
                            </div>
                            <div class="modal-body">
                                <div class="mb-3">
                                    <div class="text-secondary small mb-1">Contrat</div>
                                    <div class="fw-bold"><c:out value="${p.contract.contractNumber}"/> - <c:out value="${p.contract.user.firstname} ${p.contract.user.lastname}"/></div>
                                </div>
                                <div class="mb-3">
                                    <div class="text-secondary small mb-1">Montant</div>
                                    <div class="fw-bold"><c:out value="${p.amount}"/> €</div>
                                </div>
                                <div class="mb-3">
                                    <div class="text-secondary small mb-1">Échéance</div>
                                    <div><c:out value="${p.dueDate}"/></div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label" for="mode-${p.id}">Méthode de paiement</label>
                                    <select class="form-select" id="mode-${p.id}" name="mode" required>
                                        <option value="">Choisir un moyen de paiement</option>
                                        <c:forEach var="m" items="${modesPaiement}">
                                            <option value="${m.name()}"><c:out value="${m}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label" for="date-${p.id}">Date de paiement</label>
                                    <input type="date" class="form-control" id="date-${p.id}" name="datePaiement" max="${today}" value="${today}" required>
                                    <div class="form-text">La date de paiement ne peut pas être dans le futur.</div>
                                </div>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Annuler</button>
                                <button type="submit" class="btn btn-primary">Enregistrer</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </c:if>
    </c:forEach>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
