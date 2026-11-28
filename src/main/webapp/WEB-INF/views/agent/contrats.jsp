<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Contrats" scope="request"/>
<c:set var="activeMenu" value="contrats" scope="request"/>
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
                <h1 class="h3 fw-bold mb-1">Contrats</h1>
                <p class="text-secondary mb-0">Rechercher, créer, modifier, suspendre, résilier ou renouveler un contrat.</p>
            </div>
            <a class="btn btn-primary" href="${ctx}/agent/contrats/nouveau">Nouveau contrat</a>
        </div>

        <form class="ag-card mb-3" method="get" action="${ctx}/agent/contrats">
            <div class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label class="form-label fw-semibold small">Recherche</label>
                    <input type="text" name="q" class="form-control" placeholder="N° de contrat ou nom du client" value="${param.q}">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Statut</label>
                    <select name="status" class="form-select">
                        <option value="" ${empty param.status ? 'selected' : ''}>
                            Tous
                        </option>
                        <option value="PENDING"
                        ${param.status eq 'PENDING' ? 'selected' : ''}>
                            EN_ATTENTE
                        </option>

                        <option value="ACTIVE"
                        ${param.status eq 'ACTIVE' ? 'selected' : ''}>
                            ACTIF
                        </option>

                        <option value="SUSPENDED"
                        ${param.status eq 'SUSPENDED' ? 'selected' : ''}>
                            SUSPENDU
                        </option>

                        <option value="EXPIRED"
                        ${param.status eq 'EXPIRED' ? 'selected' : ''}>
                            EXPIRE
                        </option>

                        <option value="TERMINATED"
                        ${param.status eq 'TERMINATED' ? 'selected' : ''}>
                            RESILIE
                        </option></select>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Type d'assurance</label>
                    <select name="insuranceType" class="form-select">
                        <option value="">Tous</option>
                        <option>Automobile</option><option>Habitation</option><option>Santé</option>
                        <option>Voyage</option><option>Professionnelle</option>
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
                            <th>N° contrat</th><th>Client</th><th>Type</th><th>Période</th>
                            <th>Prime</th><th>Statut</th><th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty contracts}">
                                <tr>
                                    <td colspan="7" class="text-center">
                                        Aucun contrat ne correspond à votre recherche.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach items="${contracts}" var="contract">
                                    <tr>
                                        <td>
                                            <c:out value="${contract.contractNumber}"/>
                                        </td>

                                        <td>
                                            <c:out value="${contract.user.firstname}"/>
                                            <c:out value="${contract.user.lastname}"/>
                                        </td>

                                        <td>
                                            <c:out value="${contract.insuranceType.name}"/>
                                        </td>

                                        <td>
                                            <c:out value="${contract.startDate}"/>
                                            -
                                            <c:out value="${contract.endDate}"/>
                                        </td>

                                        <td>
                                            <c:out value="${contract.premium}"/> €
                                        </td>

                                        <td>
                                            <c:out value="${contract.status}"/>
                                        </td>

                                        <td>

                                            <c:if test="${contract.status ne 'TERMINATED'}">

                                                <a class="btn btn-sm btn-outline-secondary"
                                                   href="${ctx}/agent/contrats/modifier?id=${contract.id}">
                                                    Modifier
                                                </a>

                                            </c:if>


                                            <c:if test="${contract.status eq 'PENDING'
        or contract.status eq 'SUSPENDED'}">

                                                <form method="post"
                                                      action="${ctx}/agent/contrats/activer"
                                                      class="d-inline"
                                                      onsubmit="return confirm('Confirmer cette activation ?');">

                                                    <input type="hidden"
                                                           name="id"
                                                           value="${contract.id}">

                                                    <button type="submit"
                                                            class="btn btn-sm btn-outline-success">

                                                        <c:choose>
                                                            <c:when test="${contract.status eq 'PENDING'}">
                                                                Activer
                                                            </c:when>
                                                            <c:otherwise>
                                                                Réactiver
                                                            </c:otherwise>
                                                        </c:choose>

                                                    </button>
                                                </form>
                                            </c:if>



                                            <c:if test="${contract.status eq 'ACTIVE'}">

                                                <form method="post"
                                                      action="${ctx}/agent/contrats/suspendre"
                                                      class="d-inline"
                                                      onsubmit="return confirm('Voulez-vous suspendre ce contrat ?');">

                                                    <input type="hidden"
                                                           name="id"
                                                           value="${contract.id}">

                                                    <button type="submit"
                                                            class="btn btn-sm btn-outline-warning">
                                                        Suspendre
                                                    </button>
                                                </form>
                                            </c:if>

                                            <c:if test="${contract.status eq 'PENDING' or contract.status eq 'ACTIVE' or contract.status eq 'SUSPENDED'}">
                                                <form method="post"
                                                      action="${ctx}/agent/contrats/resilier"
                                                      class="d-inline"
                                                      onsubmit="return confirm('Voulez-vous résilier définitivement ce contrat ?');">

                                                    <input type="hidden"
                                                           name="id"
                                                           value="${contract.id}">

                                                    <button type="submit"
                                                            class="btn btn-sm btn-outline-danger">
                                                        Résilier
                                                    </button>
                                                </form>

                                            </c:if>
                                            <c:if test="${contract.status eq 'EXPIRED'}">
                                                <a class="btn btn-sm btn-outline-primary"
                                                   href="${ctx}/agent/contrats/renouveler?id=${contract.id}">
                                                    Renouveler
                                                </a>
                                            </c:if>

                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>