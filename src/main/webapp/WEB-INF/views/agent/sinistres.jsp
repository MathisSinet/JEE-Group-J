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
            <p class="text-secondary mb-0">Consulter les déclarations, analyser un sinistre et modifier son statut.</p>
        </div>

        <form class="ag-card mb-3" method="get" action="${ctx}/agent/sinistres">
            <div class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label class="form-label fw-semibold small">Recherche</label>
                    <input type="text" name="q" class="form-control" placeholder="N° de sinistre ou nom du client">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Statut</label>
                    <select name="statut" class="form-select">
                        <option value="">Tous</option>
                        <option>DECLARE</option><option>EN_ANALYSE</option><option>ACCEPTE</option>
                        <option>REFUSE</option><option>INDEMNISE</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Type de sinistre</label>
                    <select name="type" class="form-select">
                        <option value="">Tous</option>
                        <option>Dégâts des eaux</option><option>Vol</option><option>Incendie</option>
                        <option>Accident</option>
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
                            <th>N° sinistre</th><th>Client</th><th>Contrat</th><th>Type</th>
                            <th>Date</th><th>Montant estimé</th><th>Statut</th><th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td class="fw-bold">SN-2026-0087</td><td>Camille Martin</td><td>CT-2026-0143</td>
                            <td>Dégâts des eaux</td><td>28/10/2026</td><td>1 200,00 €</td>
                            <td><span class="ag-badge ag-badge-en_analyse">EN_ANALYSE</span></td>
                            <td><a class="btn btn-sm btn-primary" href="${ctx}/agent/sinistres/traitement?id=1">Traiter</a></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">SN-2026-0031</td><td>Camille Martin</td><td>CT-2026-0142</td>
                            <td>Accident</td><td>12/06/2026</td><td>3 400,00 €</td>
                            <td><span class="ag-badge ag-badge-indemnise">INDEMNISE</span></td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/sinistres/traitement?id=2">Consulter</a></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">SN-2026-0092</td><td>Léo Bernard</td><td>CT-2026-0188</td>
                            <td>Vol</td><td>02/11/2026</td><td>850,00 €</td>
                            <td><span class="ag-badge ag-badge-declare">DECLARE</span></td>
                            <td><a class="btn btn-sm btn-primary" href="${ctx}/agent/sinistres/traitement?id=3">Traiter</a></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">SN-2025-0204</td><td>Inès Dupont</td><td>CT-2025-0310</td>
                            <td>Vol</td><td>03/11/2025</td><td>600,00 €</td>
                            <td><span class="ag-badge ag-badge-refuse">REFUSE</span></td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/sinistres/traitement?id=4">Consulter</a></td>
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