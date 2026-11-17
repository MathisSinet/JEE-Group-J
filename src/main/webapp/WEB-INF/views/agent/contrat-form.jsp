<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="edition" value="${not empty contrat}" scope="request"/>
<c:set var="pageTitle" value="${edition ? 'Modifier le contrat' : 'Nouveau contrat'}" scope="request"/>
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
        <nav class="small text-secondary mb-2">
            <a href="${ctx}/agent/contrats" class="text-secondary">Contrats</a> /
            <c:out value="${edition ? 'Modifier' : 'Nouveau contrat'}"/>
        </nav>
        <h1 class="h3 fw-bold mb-4">
            <c:choose>
                <c:when test="${edition}">Modifier le contrat <c:out value="${contrat.number}"/></c:when>
                <c:otherwise>Nouveau contrat</c:otherwise>
            </c:choose>
        </h1>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger"><c:out value="${erreur}"/></div>
        </c:if>

        <form class="ag-card" method="post"
              action="${ctx}/agent/contrats/${edition ? 'modifier' : 'nouveau'}">
            <c:if test="${edition}">
                <input type="hidden" name="id" value="${contrat.id}">
            </c:if>

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label fw-semibold" for="clientId">Client</label>
                    <select class="form-select" id="clientId" name="clientId" required>
                        <option value="">Choisir un client</option>
                        <c:forEach var="cl" items="${clients}">
                            <option value="${cl.id}" ${edition and contrat.client.id == cl.id ? 'selected' : ''}>
                                <c:out value="${cl.prenom} ${cl.nom}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label fw-semibold" for="typeId">Type d'assurance</label>
                    <select class="form-select" id="typeId" name="typeId" required>
                        <option value="">Choisir un type</option>
                        <c:forEach var="t" items="${types}">
                            <option value="${t.id}" ${edition and contrat.type.id == t.id ? 'selected' : ''}>
                                <c:out value="${t.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold" for="startDate">Date de début</label>
                    <input type="date" class="form-control" id="startDate" name="startDate"
                           value="${edition ? contrat.startDate : ''}" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold" for="endDate">Date de fin</label>
                    <input type="date" class="form-control" id="endDate" name="endDate"
                           value="${edition ? contrat.endDate : ''}" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label fw-semibold" for="premium">Prime (€)</label>
                    <input type="number" step="0.01" min="0.01" class="form-control" id="premium" name="premium"
                           value="${edition ? contrat.premium : ''}" required>
                </div>
                <c:if test="${edition}">
                    <div class="col-md-4">
                        <label class="form-label fw-semibold" for="status">Statut</label>
                        <select class="form-select" id="status" name="status">
                            <c:forEach var="s" items="${statuts}">
                                <option value="${s}" ${contrat.status == s ? 'selected' : ''}>${s}</option>
                            </c:forEach>
                        </select>
                    </div>
                </c:if>
                <div class="col-12">
                    <label class="form-label fw-semibold d-block">Garanties</label>
                    <c:forEach var="g" items="${garanties}">
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="checkbox" name="garantieIds"
                                   value="${g.id}" id="g${g.id}"
                                   ${edition and contrat.coverageIds.contains(g.id) ? 'checked' : ''}>
                            <label class="form-check-label" for="g${g.id}"><c:out value="${g.name}"/></label>
                        </div>
                    </c:forEach>
                </div>
            </div>
            <hr class="my-4">
            <div class="d-flex justify-content-end gap-2">
                <a class="btn btn-outline-secondary" href="${ctx}/agent/contrats">Annuler</a>
                <button type="submit" class="btn btn-primary">
                    <c:out value="${edition ? 'Enregistrer les modifications' : 'Créer le contrat'}"/>
                </button>
            </div>
        </form>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>