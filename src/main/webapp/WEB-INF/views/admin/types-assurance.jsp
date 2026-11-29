<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Types d'assurance"/><c:set var="activeMenu" value="types-assurance"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Types d'assurance</h1><p>Créez et modifiez les offres proposées aux clients, avec leurs garanties disponibles.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>
    <c:if test="${not empty erreur}"><p class="ag-alert-error"><c:out value="${erreur}"/></p></c:if>
    <section class="ag-card" style="margin-bottom:24px"><div class="ag-card__head"><h2><c:choose><c:when test="${not empty typeModifie}">Modifier l'offre</c:when><c:otherwise>Nouvelle offre</c:otherwise></c:choose></h2></div>
        <form method="post" action="${ctx}/admin/types-assurance" class="ag-form-grid"><input type="hidden" name="id" value="${typeModifie.id}">
            <label>Nom<input class="ag-input" name="name" maxlength="50" required value="<c:out value='${typeModifie.name}'/>"/></label>
            <label>Prime de base (€)<input class="ag-input" type="number" name="basePremium" min="0" step="0.01" required value="${typeModifie.basePremium}"/></label>
            <label class="ag-form-grid__wide">Description<textarea class="ag-input" name="description" rows="3" required><c:out value="${typeModifie.description}"/></textarea></label>
            <div class="ag-form-grid__wide">
                <div class="ag-strong" style="margin-bottom:6px">Garanties disponibles</div>
                <c:forEach items="${garanties}" var="g"><label style="display:inline-flex;align-items:center;gap:6px;margin:4px 18px 4px 0"><input type="checkbox" name="coverageIds" value="${g.id}" <c:if test="${garantiesCochees.contains(g.id)}">checked</c:if>> <c:out value="${g.name}"/></label></c:forEach>
                <c:if test="${empty garanties}"><span class="ag-muted">Aucune garantie n'existe encore. <a href="${ctx}/admin/garanties">Créer une garantie</a></span></c:if>
            </div>
            <div class="ag-form-grid__wide ag-actions"><button class="ag-btn ag-btn--primary" type="submit">Enregistrer</button><c:if test="${not empty typeModifie}"><a class="ag-btn ag-btn--outline" href="${ctx}/admin/types-assurance">Annuler</a></c:if></div>
        </form>
    </section>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2>Offres existantes</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>Nom</th><th>Description</th><th>Garanties</th><th>Prime de base</th><th>Actions</th></tr></thead><tbody>
        <c:forEach items="${typesAssurance}" var="t"><tr><td class="ag-strong"><c:out value="${t.name}"/></td><td><c:out value="${t.description}"/></td><td><c:forEach items="${garantiesParType[t.id]}" var="g"><span class="ag-chip" style="padding:2px 10px;font-size:12px;margin:2px"><c:out value="${g.name}"/></span></c:forEach><c:if test="${empty garantiesParType[t.id]}"><span class="ag-muted">Aucune</span></c:if></td><td><fmt:formatNumber value="${t.basePremium}" minFractionDigits="2" maxFractionDigits="2"/> €</td><td><div class="ag-actions"><a class="ag-btn ag-btn--outline" href="${ctx}/admin/types-assurance?edit=${t.id}">Modifier</a><form method="post" action="${ctx}/admin/types-assurance" onsubmit="return confirm('Supprimer ce type d’assurance ?')"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${t.id}"><button class="ag-btn ag-btn--outline-primary" type="submit">Supprimer</button></form></div></td></tr></c:forEach>
        <c:if test="${empty typesAssurance}"><tr><td colspan="5" class="ag-empty">Aucune offre configurée.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
