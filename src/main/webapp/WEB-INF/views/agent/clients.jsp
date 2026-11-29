<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Clients" scope="request"/><c:set var="activeMenu" value="clients" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head><%@ include file="/WEB-INF/views/layout/head.jspf" %></head>
<body>
    <div class="ag-app"><%@ include file="/WEB-INF/views/layout/sidebar-agent.jspf" %><main class="ag-main">
    <div class="mb-4">
        <h1 class="h3 fw-bold mb-1">Clients</h1>
        <p class="text-secondary mb-0">Clients enregistrés et contrats actifs.</p>
    </div>
    <form class="ag-card mb-3" method="get" action="${ctx}/agent/clients">
        <div class="row g-3 align-items-end">
            <div class="col-md-9">
                <label class="form-label fw-semibold small">Recherche</label>
                <input type="text" name="q" value="${param.q}" class="form-control" placeholder="Nom, prénom ou e-mail">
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
                    <th>Nom</th>
                    <th>E-mail</th>
                    <th>Inscrit le</th>
                    <th>Contrats actifs</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                    <c:forEach var="client" items="${clients}">
                        <tr>
                            <td class="fw-bold"><c:out value="${client.firstname} ${client.lastname}"/></td>
                            <td><c:out value="${client.email}"/></td><td>—</td><td><c:out value="${client.activeContracts}"/></td>
                            <td><a class="btn btn-sm btn-outline-secondary" href="${ctx}/agent/contrats?q=${client.lastname}">Voir les contrats</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty clients}">
                        <tr>
                            <td colspan="5" class="text-center text-secondary py-4">Aucun client trouvé.</td>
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
