<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Traitement du sinistre" scope="request"/>
<c:set var="activeMenu" value="sinistres" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<div class="ag-app">
    <t:sidebar/>
    <main class="ag-main">
    <nav class="small text-secondary mb-2">
        <a href="${ctx}/agent/sinistres" class="text-secondary">Sinistres</a>
        / Traitement
    </nav>
        <div class="d-flex justify-content-between align-items-start mb-4">
            <div>
                <h1 class="h3 fw-bold mb-1">Sinistre #<c:out value="${sinistre.id}"/></h1>
                <p class="text-secondary mb-0">
                    <c:out value="${sinistre.claimType.name}"/> · contrat <c:out value="${sinistre.contract.contractNumber}"/> · <c:out value="${sinistre.contract.user.firstname} ${sinistre.contract.user.lastname}"/>
                </p>
            </div>
            <span class="ag-badge fs-6">
                <c:out value="${sinistre.status}"/>
            </span>
        </div>
        <c:if test="${not empty erreur}">
            <div class="alert alert-danger">
                <c:out value="${erreur}"/>
            </div>
        </c:if>
        <div class="row g-3">
            <div class="col-lg-7">
                <div class="ag-card mb-3">
                    <h2 class="h6 fw-bold mb-3">Déclaration</h2>
                    <dl class="row mb-0">
                        <dt class="col-sm-4">Date</dt>
                        <dd class="col-sm-8">
                            <c:out value="${sinistre.date}"/>
                        </dd>
                        <dt class="col-sm-4">Montant estimé</dt>
                        <dd class="col-sm-8">
                            <c:out value="${sinistre.estimatedDeductible}"/> €
                        </dd>
                        <dt class="col-sm-4">Description</dt>
                        <dd class="col-sm-8">
                            <c:out value="${sinistre.description}"/>
                        </dd>
                    </dl>
                </div>
                <div class="ag-card">
                    <h2 class="h6 fw-bold mb-3">Commentaires</h2>
                    <c:forEach var="comment" items="${commentaires}">
                        <div class="border-start border-3 ps-3 mb-3" style="border-color:var(--ag-teal)!important">
                            <div class="small text-secondary">
                                <c:out value="${comment.author.firstname} ${comment.author.lastname}"/> · <c:out value="${comment.createdAt}"/>
                            </div>
                            <c:out value="${comment.content}"/>
                        </div>
                    </c:forEach>
                    <c:if test="${empty commentaires}">
                        <p class="text-secondary">Aucun commentaire.</p>
                    </c:if>
                    <form method="post" action="${ctx}/agent/sinistres/commentaire">
                        <input type="hidden" name="id" value="${sinistre.id}">
                        <textarea class="form-control mb-2" name="commentaire" rows="3" placeholder="Ajouter un commentaire" required></textarea>
                        <button class="btn btn-outline-primary btn-sm">Ajouter le commentaire</button>
                    </form>
                </div>
            </div>
            <div class="col-lg-5">
                <form class="ag-card" method="post" action="${ctx}/agent/sinistres/traitement">
                    <input type="hidden" name="id" value="${sinistre.id}">
                    <h2 class="h6 fw-bold mb-3">Décision</h2>
                    <label class="form-label fw-semibold" for="statut">Statut</label>
                    <select class="form-select mb-3" id="statut" name="statut">
                        <c:forEach var="s" items="${statutsSinistre}">
                            <option value="${s}" ${sinistre.status eq s ? 'selected' : ''}><c:out value="${s}"/></option>
                        </c:forEach>
                    </select>
                    <div class="d-flex justify-content-end gap-2">
                        <a class="btn btn-outline-secondary" href="${ctx}/agent/sinistres">Annuler</a>
                        <button class="btn btn-primary">Enregistrer</button>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
