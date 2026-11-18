<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Traitement du sinistre" scope="request"/>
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
        <nav class="small text-secondary mb-2">
            <a href="${ctx}/agent/sinistres" class="text-secondary">Sinistres</a> / Traitement
        </nav>
        <div class="d-flex justify-content-between align-items-start mb-4">
            <div>
                <h1 class="h3 fw-bold mb-1">Sinistre SN-2026-0087</h1>
                <p class="text-secondary mb-0">Dégâts des eaux · contrat CT-2026-0143 · Camille Martin</p>
            </div>
            <span class="ag-badge ag-badge-en_analyse fs-6">EN_ANALYSE</span>
        </div>

        <c:if test="${not empty erreur}">
            <div class="alert alert-danger"><c:out value="${erreur}"/></div>
        </c:if>

        <div class="row g-3">
            <div class="col-lg-7">
                <div class="ag-card mb-3">
                    <h2 class="h6 fw-bold mb-3">Déclaration</h2>
                    <dl class="row mb-0">
                        <dt class="col-sm-4">Date du sinistre</dt><dd class="col-sm-8">28/10/2026</dd>
                        <dt class="col-sm-4">Montant estimé</dt><dd class="col-sm-8">1 200,00 €</dd>
                        <dt class="col-sm-4">Description</dt>
                        <dd class="col-sm-8">Fuite sous l'évier de la cuisine, parquet et meuble bas endommagés.</dd>
                    </dl>
                </div>

                <div class="ag-card mb-3">
                    <h2 class="h6 fw-bold mb-3">Pièces justificatives</h2>
                    <ul class="list-unstyled mb-0">
                        <li class="mb-1"><i class="bi bi-file-earmark-image"></i> photos-cuisine.zip <span class="text-secondary small">2,4 Mo</span></li>
                        <li><i class="bi bi-file-earmark-pdf"></i> devis-plombier.pdf <span class="text-secondary small">180 Ko</span></li>
                    </ul>
                </div>

                <div class="ag-card">
                    <h2 class="h6 fw-bold mb-3">Commentaires</h2>
                    <div class="border-start border-3 ps-3 mb-3" style="border-color: var(--ag-teal) !important;">
                        <div class="small text-secondary">Sofia Laurent · 29/10/2026</div>
                        Photos reçues, devis cohérent. En attente de l'avis de l'expert.
                    </div>
                    <form method="post" action="${ctx}/agent/sinistres/commentaire">
                        <input type="hidden" name="id" value="1">
                        <textarea class="form-control mb-2" name="commentaire" rows="3" placeholder="Ajouter un commentaire" required></textarea>
                        <button class="btn btn-outline-primary btn-sm" type="submit">Ajouter le commentaire</button>
                    </form>
                </div>
            </div>

            <div class="col-lg-5">
                <form class="ag-card" method="post" action="${ctx}/agent/sinistres/traitement">
                    <input type="hidden" name="id" value="1">
                    <h2 class="h6 fw-bold mb-3">Décision</h2>

                    <label class="form-label fw-semibold" for="statut">Statut</label>
                    <select class="form-select mb-3" id="statut" name="statut">
                        <option>DECLARE</option>
                        <option selected>EN_ANALYSE</option>
                        <option>ACCEPTE</option>
                        <option>REFUSE</option>
                        <option>INDEMNISE</option>
                    </select>

                    <label class="form-label fw-semibold" for="montant">Montant d'indemnisation (€)</label>
                    <input type="number" step="0.01" min="0" class="form-control mb-3" id="montant" name="montant">

                    <div class="d-flex justify-content-end gap-2">
                        <a class="btn btn-outline-secondary" href="${ctx}/agent/sinistres">Annuler</a>
                        <button class="btn btn-primary" type="submit">Enregistrer</button>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>