<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Contrats"/><c:set var="activeMenu" value="contrats"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Tous les contrats</h1><p>Consultation de l'ensemble des contrats d'assurance.</p></div></header>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2><c:out value="${contrats.size()}"/> contrats</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>N°</th><th>Client</th><th>Assurance</th><th>Période</th><th>Prime</th><th>Statut</th></tr></thead><tbody>
        <c:forEach items="${contrats}" var="contrat"><tr><td class="ag-strong"><c:out value="${contrat.contractNumber}"/></td><td><c:out value="${contrat.user.firstname} ${contrat.user.lastname}"/><br><span class="ag-muted"><c:out value="${contrat.user.email}"/></span></td><td><c:out value="${contrat.insuranceType.name}"/></td><td><c:out value="${contrat.startDate}"/> – <c:out value="${contrat.endDate}"/></td><td><fmt:formatNumber value="${contrat.premium}" minFractionDigits="2" maxFractionDigits="2"/> €</td><td><c:out value="${contrat.status}"/></td></tr></c:forEach>
        <c:if test="${empty contrats}"><tr><td colspan="6" class="ag-empty">Aucun contrat enregistré.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
