<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Garanties" scope="request"/>
<c:set var="activeMenu" value="garanties" scope="request"/>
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
                <h1 class="h3 fw-bold mb-1">Garanties</h1>
                <p class="text-secondary mb-0">Garanties proposées et association aux contrats.</p>
            </div>
            <button class="btn btn-primary" type="button" data-bs-toggle="collapse" data-bs-target="#form-garantie">Nouvelle garantie</button>
        </div>
        <c:if test="${not empty erreur}">
            <div class="alert alert-danger">
                <c:out value="${erreur}"/>
            </div>
        </c:if>
        <form id="form-garantie" class="ag-card mb-3 collapse" method="post" action="${ctx}/agent/garanties">
            <div class="row g-3 align-items-end">
                <div class="col-md-4">
                    <label class="form-label" for="nom">Nom</label>
                    <input type="text" class="form-control" id="nom" name="nom" required>
                </div>
                <div class="col-md-6">
                    <label class="form-label" for="description">Description</label>
                    <input type="text" class="form-control" id="description" name="description">
                </div>
                <div class="col-md-auto d-grid">
                    <button class="btn btn-primary">Créer</button>
                </div>
            </div>
        </form>
        <div class="ag-card mb-3">
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead>
                    <tr class="text-secondary small">
                        <th>Garantie</th>
                        <th>Description</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="g" items="${garanties}">
                        <tr>
                            <td class="fw-bold">
                                <c:out value="${g.name}"/>
                            </td>
                            <td>
                                <c:out value="${g.description}"/>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty garanties}">
                        <tr>
                            <td colspan="2" class="text-center text-secondary py-4">Aucune garantie enregistrée.</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
        <form class="ag-card" method="post" action="${ctx}/agent/garanties/associer">
            <h2 class="h6 fw-bold mb-3">Associer une garantie à un contrat</h2>
            <div class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label class="form-label" for="contratId">Contrat</label>
                    <select class="form-select" id="contratId" name="contratId" required>
                        <option value="">Choisir</option>
                        <c:forEach var="ct" items="${contrats}">
                            <option value="${ct.id}"><c:out value="${ct.contractNumber}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-5">
                    <label class="form-label" for="garantieId">Garantie</label>
                    <select class="form-select" id="garantieId" name="garantieId" required>
                        <option value="">Choisir</option>
                        <c:forEach var="g" items="${garanties}">
                            <option value="${g.id}"><c:out value="${g.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-auto d-grid">
                    <button class="btn btn-primary">Associer</button>
                </div>
            </div>
        </form>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
