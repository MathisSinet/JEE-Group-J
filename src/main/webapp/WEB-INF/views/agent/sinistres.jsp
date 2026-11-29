<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Sinistres" scope="request"/>
<c:set var="activeMenu" value="sinistres" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<div class="ag-app">
    <%@ include file="/WEB-INF/views/layout/sidebar-agent.jspf" %>
    <main class="ag-main">
        <div class="mb-4">
            <h1 class="h3 fw-bold mb-1">Sinistres</h1>
            <p class="text-secondary mb-0">Déclarations enregistrées dans la base de données.</p>
        </div>
        <form class="ag-card mb-3" method="get" action="${ctx}/agent/sinistres">
            <div class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label class="form-label fw-semibold small">Recherche</label>
                    <input type="text" name="q" value="${param.q}" class="form-control" placeholder="N° de sinistre ou nom du client">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Statut</label>
                    <select name="statut" class="form-select">
                        <option value="">Tous</option>
                        <c:forEach var="s" items="${statutsSinistre}">
                            <option value="${s}" ${param.statut eq s ? 'selected' : ''}>${s}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Type</label>
                    <select name="type" class="form-select">
                        <option value="">Tous</option>
                        <c:forEach var="t" items="${typesSinistre}">
                            <option value="${t.id}" ${param.type eq t.id ? 'selected' : ''}><c:out value="${t.name}"/></option>
                        </c:forEach>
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
                        <th>N° sinistre</th>
                        <th>Client</th>
                        <th>Contrat</th>
                        <th>Type</th>
                        <th>Date</th>
                        <th>Montant estimé</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="s" items="${sinistres}">
                        <tr>
                            <td class="fw-bold">
                                <c:out value="${s.id}"/>
                            </td>
                            <td>
                                <c:out value="${s.contract.user.firstname} ${s.contract.user.lastname}"/>
                            </td>
                            <td>
                                <c:out value="${s.contract.contractNumber}"/>
                            </td>
                            <td>
                                <c:out value="${s.claimType.name}"/>
                            </td>
                            <td>
                                <c:out value="${s.date}"/>
                            </td>
                            <td>
                                <c:out value="${s.estimatedDeductible}"/> €
                            </td>
                            <td>
                                <span class="ag-badge">
                                    <c:out value="${s.status}"/>
                                </span>
                            </td>
                            <td>
                                <a class="btn btn-sm btn-primary" href="${ctx}/agent/sinistres/traitement?id=${s.id}">Traiter</a>
                            </td>
                        </tr>
                    </c:forEach>
                        <c:if test="${empty sinistres}">
                            <tr>
                                <td colspan="8" class="text-center text-secondary py-4">Aucun sinistre trouvé.</td>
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
