<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Administration"/><c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Administration</h1><p>Vue globale de l'activité AssurGest.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>

    <%-- ===== Statistiques clients ===== --%>
    <h2 style="margin:0 0 12px">Statistiques clients</h2>
    <section class="ag-kpis" aria-label="Statistiques clients">
        <article class="ag-kpi"><div class="ag-kpi__label">Nombre total de clients</div><div class="ag-kpi__value"><c:out value="${nbClients}"/></div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Nouveaux clients</div><div class="ag-kpi__value"><c:out value="${nbNouveauxClients}"/></div><div class="ag-kpi__hint">Premier contrat sur les 30 derniers jours</div></article>
    </section>
    <section class="ag-card" style="margin-top:16px">
        <div class="ag-card__head"><h2>Répartition des clients par type d'assurance</h2></div>
        <div class="ag-bars">
            <c:forEach var="e" items="${clientsParType}">
                <div>
                    <div class="ag-bar__head"><span><c:out value="${e.key}"/></span><strong><c:out value="${e.value}"/></strong></div>
                    <div class="ag-bar__track"><div class="ag-bar__fill" style="width:${maxClientsParType == 0 ? 0 : (e.value * 100) / maxClientsParType}%"></div></div>
                </div>
            </c:forEach>
            <c:if test="${empty clientsParType}"><p class="ag-muted">Aucun type d'assurance configuré.</p></c:if>
        </div>
    </section>

    <%-- ===== Statistiques contrats ===== --%>
    <h2 style="margin:32px 0 12px">Statistiques contrats</h2>
    <section class="ag-kpis" aria-label="Statistiques contrats">
        <article class="ag-kpi"><div class="ag-kpi__label">Contrats actifs</div><div class="ag-kpi__value"><c:out value="${nbContratsActifs}"/></div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Contrats expirés</div><div class="ag-kpi__value"><c:out value="${nbContratsExpires}"/></div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Contrats résiliés</div><div class="ag-kpi__value"><c:out value="${nbContratsResilies}"/></div></article>
    </section>
    <section class="ag-card" style="margin-top:16px">
        <div class="ag-card__head"><h2>Évolution du nombre de contrats</h2><span class="ag-muted">Nouveaux contrats par mois, 12 derniers mois</span></div>
        <div style="position:relative;height:260px"><canvas id="chartContrats"></canvas></div>
    </section>

    <%-- ===== Statistiques financières ===== --%>
    <h2 style="margin:32px 0 12px">Statistiques financières</h2>
    <section class="ag-kpis" aria-label="Statistiques financières">
        <article class="ag-kpi"><div class="ag-kpi__label">Chiffre d'affaires</div><div class="ag-kpi__value"><fmt:formatNumber value="${chiffreAffaires}" minFractionDigits="2" maxFractionDigits="2"/> €</div><div class="ag-kpi__hint">Paiements réglés</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Montant des primes</div><div class="ag-kpi__value"><fmt:formatNumber value="${montantPrimes}" minFractionDigits="2" maxFractionDigits="2"/> €</div><div class="ag-kpi__hint">Primes des contrats actifs</div></article>
    </section>
    <section class="ag-card" style="margin-top:16px">
        <div class="ag-card__head"><h2>Évolution des revenus</h2><span class="ag-muted">Paiements réglés par mois, 12 derniers mois</span></div>
        <div style="position:relative;height:260px"><canvas id="chartRevenus"></canvas></div>
    </section>

    <section class="ag-card" style="margin-top:24px"><div class="ag-card__head"><h2>Accès rapides</h2></div><div class="ag-actions">
        <a class="ag-btn ag-btn--primary" href="${ctx}/admin/utilisateurs">Gérer les utilisateurs</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/types-assurance">Gérer les assurances</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/contrats">Consulter les contrats</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/sinistres">Suivre les sinistres</a>
    </div></section>
</main>

<script src="${ctx}/assets/js/chart.js"></script>
<script>
    (function () {
        var labels = [<c:forEach var="m" items="${moisLabels}" varStatus="s">"${m}"<c:if test="${!s.last}">,</c:if></c:forEach>];
        var contrats = [<c:forEach var="v" items="${evolutionContrats}" varStatus="s">${v}<c:if test="${!s.last}">,</c:if></c:forEach>];
        var revenus = [<c:forEach var="v" items="${evolutionRevenus}" varStatus="s">${v}<c:if test="${!s.last}">,</c:if></c:forEach>];

        Chart.defaults.maintainAspectRatio = false;

        new Chart(document.getElementById('chartContrats'), {
            type: 'line',
            data: { labels: labels, datasets: [{ label: 'Nouveaux contrats', data: contrats,
                    borderColor: '#0B6E6E', backgroundColor: '#0B6E6E', tension: 0.3 }] },
            options: { plugins: { legend: { display: false } },
                       scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
        });

        new Chart(document.getElementById('chartRevenus'), {
            type: 'bar',
            data: { labels: labels, datasets: [{ label: 'Revenus (€)', data: revenus, backgroundColor: '#0B6E6E' }] },
            options: { plugins: { legend: { display: false } },
                       scales: { y: { beginAtZero: true } } }
        });
    })();
</script>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
