<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Clients" scope="request"/>
<c:set var="activeMenu" value="clients" scope="request"/>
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
            <h1 class="h3 fw-bold mb-1">Clients</h1>
            <p class="text-secondary mb-0">Consulter les clients et leurs contrats.</p>
        </div>

        <form class="ag-card mb-3" method="get" action="${ctx}/agent/clients">
            <div class="row g-3 align-items-end">
                <div class="col-md-9">
                    <label class="form-label fw-semibold small">Recherche</label>
                    <input type="text" name="q" class="form-control" placeholder="Nom, prénom ou e-mail">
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
                            <th>Nom</th><th>E-mail</th><th>Inscrit le</th>
                            <th>Contrats actifs</th><th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td class="fw-bold">Camille Martin</td><td>c.martin@exemple.fr</td>
                            <td>12/01/2025</td><td>3</td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/contrats?q=Martin">Voir les contrats</a></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">Léo Bernard</td><td>l.bernard@exemple.fr</td>
                            <td>03/04/2026</td><td>1</td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/contrats?q=Bernard">Voir les contrats</a></td>
                        </tr>
                        <tr>
                            <td class="fw-bold">Inès Dupont</td><td>i.dupont@exemple.fr</td>
                            <td>20/09/2024</td><td>0</td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/contrats?q=Dupont">Voir les contrats</a></td>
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