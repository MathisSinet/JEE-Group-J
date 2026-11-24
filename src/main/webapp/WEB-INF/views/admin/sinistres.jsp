<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Sinistres"/><c:set var="activeMenu" value="sinistres"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Tous les sinistres</h1><p>Vue globale des déclarations et de leur état de traitement.</p></div></header>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2><c:out value="${sinistres.size()}"/> sinistres</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>Date</th><th>Client</th><th>Contrat</th><th>Type</th><th>Description</th><th>Franchise estimée</th><th>Statut</th></tr></thead><tbody>
        <c:forEach items="${sinistres}" var="sinistre"><tr><td><c:out value="${sinistre.date}"/></td><td><c:out value="${sinistre.contract.user.firstname} ${sinistre.contract.user.lastname}"/></td><td><c:out value="${sinistre.contract.contractNumber}"/></td><td><c:out value="${sinistre.claimType.name}"/></td><td><c:out value="${sinistre.description}"/></td><td><fmt:formatNumber value="${sinistre.estimatedDeductible}" minFractionDigits="2" maxFractionDigits="2"/> €</td><td><c:out value="${sinistre.status}"/></td></tr></c:forEach>
        <c:if test="${empty sinistres}"><tr><td colspan="7" class="ag-empty">Aucun sinistre enregistré.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
