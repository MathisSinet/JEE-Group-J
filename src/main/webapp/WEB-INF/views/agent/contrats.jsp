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
                    <input type="text" name="q" class="form-control" placeholder="N° de contrat ou nom du client">
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Statut</label>
                    <select name="statut" class="form-select">
                        <option value="">Tous</option>
                        <option>EN_ATTENTE</option><option>ACTIF</option><option>SUSPENDU</option>
                        <option>EXPIRE</option><option>RESILIE</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label fw-semibold small">Type d'assurance</label>
                    <select name="type" class="form-select">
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
                        <tr>
                            <td class="fw-bold">CT-2026-0142</td><td>Camille Martin</td><td>Automobile</td>
                            <td>01/03/26 – 28/02/27</td><td>84,50 €/mois</td>
                            <td><span class="ag-badge ag-badge-actif">ACTIF</span></td>
                            <td class="text-nowrap">
                                <a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/contrats/modifier?id=1">Modifier</a>
                                <a class="btn btn-sm btn-outline-secondary" href="#">Suspendre</a>
                                <a class="btn btn-sm btn-outline-danger" href="#">Résilier</a>
                            </td>
                        </tr>
                        <tr>
                            <td class="fw-bold">CT-2026-0201</td><td>Camille Martin</td><td>Voyage</td>
                            <td>20/11/26 – 04/12/26</td><td>48,00 €</td>
                            <td><span class="ag-badge ag-badge-en_attente">EN_ATTENTE</span></td>
                            <td class="text-nowrap">
                                <a class="btn btn-sm btn-outline-secondary" href="#">Modifier</a>
                                <a class="btn btn-sm btn-outline-danger" href="#">Résilier</a>
                            </td>
                        </tr>
                        <tr>
                            <td class="fw-bold">CT-2025-0398</td><td>Camille Martin</td><td>Santé</td>
                            <td>01/01/25 – 31/12/25</td><td>61,00 €/mois</td>
                            <td><span class="ag-badge ag-badge-expire">EXPIRE</span></td>
                            <td><a class="btn btn-sm btn-primary" href="#">Renouveler</a></td>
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