<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Statistiques" scope="request"/>
<c:set var="activeMenu" value="statistiques" scope="request"/>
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
        <h1 class="h3 fw-bold mb-1">Statistiques</h1>
        <p class="text-secondary mb-0">Données calculées depuis les contrats, paiements et sinistres enregistrés.</p>
    </div>
    <div class="row g-3 mb-3">
        <div class="col-6 col-lg-3">
            <div class="ag-card">
                <div class="text-secondary small">Clients</div>
                <div class="fs-2 fw-bold"><c:out value="${nbClients}"/></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="ag-card">
                <div class="text-secondary small">Contrats actifs</div>
                <div class="fs-2 fw-bold"><c:out value="${nbContratsActifs}"/></div>
                <div class="text-secondary small"><c:out value="${nbContratsExpires}"/> expirés · <c:out value="${nbContratsResilies}"/> résiliés</div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="ag-card">
                <div class="text-secondary small">Paiements effectués ce mois (k€)</div>
                <div class="fs-2 fw-bold"><c:out value="${primesMois}"/></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="ag-card">
                <div class="text-secondary small">Sinistres indemnisés ce mois (k€)</div>
                <div class="fs-2 fw-bold"><c:out value="${indemnisationsMois}"/></div>
            </div>
        </div>
    </div>
    <div class="row g-3">
        <div class="col-lg-6">
            <div class="ag-card">
                <h2 class="h6 fw-bold mb-3">Nouveaux contrats sur 6 mois</h2>
                <canvas id="chartContrats" height="180"></canvas>
            </div>
        </div>
        <div class="col-lg-6">
            <div class="ag-card">
                <h2 class="h6 fw-bold mb-3">Paiements et indemnisations (k€)</h2>
                <canvas id="chartFinances" height="180"></canvas>
            </div>
        </div>
    </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
const mois=[<c:forEach var="m" items="${mois}" varStatus="s">"${m}"<c:if test="${!s.last}">,</c:if></c:forEach>];
const contrats=[<c:forEach var="n" items="${serieContrats}" varStatus="s"><c:out value="${n}"/><c:if test="${!s.last}">,</c:if></c:forEach>];
const primes=[<c:forEach var="n" items="${seriePrimes}" varStatus="s"><c:out value="${n}"/><c:if test="${!s.last}">,</c:if></c:forEach>];
const indemnites=[<c:forEach var="n" items="${serieIndemnisations}" varStatus="s"><c:out value="${n}"/><c:if test="${!s.last}">,</c:if></c:forEach>];
new Chart(document.getElementById('chartContrats'),{type:'line',data:{labels:mois,datasets:[{label:'Contrats créés',data:contrats,borderColor:'#0b6e6e',backgroundColor:'#0b6e6e',tension:.3}]}});
new Chart(document.getElementById('chartFinances'),{type:'bar',data:{labels:mois,datasets:[{label:'Paiements effectués',data:primes,backgroundColor:'#0b6e6e'},{label:'Indemnisations estimées',data:indemnites,backgroundColor:'#f0b44c'}]}});
</script>
</body>
</html>
