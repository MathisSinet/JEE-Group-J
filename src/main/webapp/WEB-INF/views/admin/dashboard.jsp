<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Administration"/><c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Administration</h1><p>Vue globale de l'activité AssurGest.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>
    <section class="ag-kpis" aria-label="Indicateurs de performance">
        <article class="ag-kpi"><div class="ag-kpi__label">Utilisateurs</div><div class="ag-kpi__value"><c:out value="${nbUtilisateurs}"/></div><div class="ag-kpi__hint"><c:out value="${nbClients}"/> clients · <c:out value="${nbAgents}"/> agents</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Contrats</div><div class="ag-kpi__value"><c:out value="${nbContrats}"/></div><div class="ag-kpi__hint"><c:out value="${nbContratsActifs}"/> actifs</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Sinistres</div><div class="ag-kpi__value"><c:out value="${nbSinistres}"/></div><div class="ag-kpi__hint"><c:out value="${nbSinistresEnCours}"/> à traiter</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Types d'assurance</div><div class="ag-kpi__value"><c:out value="${nbTypesAssurance}"/></div><div class="ag-kpi__hint">Offres configurées</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Cotisations encaissées</div><div class="ag-kpi__value"><fmt:formatNumber value="${montantPaiements}" minFractionDigits="2" maxFractionDigits="2"/> €</div><div class="ag-kpi__hint">Paiements réglés</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Paiements en retard</div><div class="ag-kpi__value"><c:out value="${paiementsEnRetard}"/></div><div class="ag-kpi__hint">À régulariser</div></article>
        <article class="ag-kpi"><div class="ag-kpi__label">Ratio sinistres / contrats</div><div class="ag-kpi__value"><fmt:formatNumber value="${tauxSinistres}" minFractionDigits="1" maxFractionDigits="1"/> %</div><div class="ag-kpi__hint">Indicateur de portefeuille</div></article>
    </section>
    <section class="ag-card" style="margin-top:24px"><div class="ag-card__head"><h2>Accès rapides</h2></div><div class="ag-actions">
        <a class="ag-btn ag-btn--primary" href="${ctx}/admin/utilisateurs">Gérer les utilisateurs</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/types-assurance">Gérer les assurances</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/contrats">Consulter les contrats</a><a class="ag-btn ag-btn--outline" href="${ctx}/admin/sinistres">Suivre les sinistres</a>
    </div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
