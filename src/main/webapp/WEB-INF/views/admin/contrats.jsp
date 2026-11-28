<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Contrats"/><c:set var="activeMenu" value="contrats"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Tous les contrats</h1><p>Consultation des contrats d'assurance et association de leurs garanties.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>
    <c:if test="${not empty erreur}"><p class="ag-alert-error"><c:out value="${erreur}"/></p></c:if>
    <c:if test="${not empty contratModifie}">
        <section class="ag-card" style="margin-bottom:24px"><div class="ag-card__head"><h2>Garanties du contrat n° <c:out value="${contratModifie.contractNumber}"/></h2></div>
            <p class="ag-muted">Type d'assurance : <strong><c:out value="${contratModifie.insuranceType.name}"/></strong>. Seules les garanties proposées pour ce type peuvent être associées.</p>
            <form method="post" action="${ctx}/admin/contrats"><input type="hidden" name="contractId" value="${contratModifie.id}">
                <div>
                    <c:forEach items="${garantiesDisponibles}" var="g"><label style="display:inline-flex;align-items:center;gap:6px;margin:4px 18px 4px 0"><input type="checkbox" name="coverageIds" value="${g.id}" <c:if test="${garantiesCochees.contains(g.id)}">checked</c:if>> <c:out value="${g.name}"/></label></c:forEach>
                    <c:if test="${empty garantiesDisponibles}"><span class="ag-muted">Aucune garantie n'est disponible pour ce type. <a href="${ctx}/admin/types-assurance?edit=${contratModifie.insuranceType.id}">Configurer le type d'assurance</a></span></c:if>
                </div>
                <div class="ag-actions" style="margin-top:16px"><button class="ag-btn ag-btn--primary" type="submit">Enregistrer</button><a class="ag-btn ag-btn--outline" href="${ctx}/admin/contrats">Annuler</a></div>
            </form>
        </section>
    </c:if>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2><c:out value="${contrats.size()}"/> contrats</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>N°</th><th>Client</th><th>Assurance</th><th>Période</th><th>Prime</th><th>Statut</th><th>Garanties</th><th>Actions</th></tr></thead><tbody>
        <c:forEach items="${contrats}" var="contrat"><tr><td class="ag-strong"><c:out value="${contrat.contractNumber}"/></td><td><c:out value="${contrat.user.firstname} ${contrat.user.lastname}"/><br><span class="ag-muted"><c:out value="${contrat.user.email}"/></span></td><td><c:out value="${contrat.insuranceType.name}"/></td><td><c:out value="${contrat.startDate}"/> – <c:out value="${contrat.endDate}"/></td><td><fmt:formatNumber value="${contrat.premium}" minFractionDigits="2" maxFractionDigits="2"/> €</td><td><c:out value="${contrat.status}"/></td><td><c:forEach items="${garantiesParContrat[contrat.id]}" var="g"><span class="ag-chip" style="padding:2px 10px;font-size:12px;margin:2px"><c:out value="${g.name}"/></span></c:forEach><c:if test="${empty garantiesParContrat[contrat.id]}"><span class="ag-muted">Aucune</span></c:if></td><td><a class="ag-btn ag-btn--outline" href="${ctx}/admin/contrats?edit=${contrat.id}">Garanties</a></td></tr></c:forEach>
        <c:if test="${empty contrats}"><tr><td colspan="8" class="ag-empty">Aucun contrat enregistré.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
