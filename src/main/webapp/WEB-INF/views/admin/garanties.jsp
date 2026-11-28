<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Garanties"/><c:set var="activeMenu" value="garanties"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Garanties</h1><p>Créez et modifiez les couvertures proposées dans les contrats d'assurance.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>
    <c:if test="${not empty erreur}"><p class="ag-alert-error"><c:out value="${erreur}"/></p></c:if>
    <section class="ag-card" style="margin-bottom:24px"><div class="ag-card__head"><h2><c:choose><c:when test="${not empty garantieModifiee}">Modifier la garantie</c:when><c:otherwise>Nouvelle garantie</c:otherwise></c:choose></h2></div>
        <form method="post" action="${ctx}/admin/garanties" class="ag-form-grid"><input type="hidden" name="id" value="${garantieModifiee.id}">
            <label>Nom<input class="ag-input" name="name" maxlength="50" required value="<c:out value='${garantieModifiee.name}'/>"/></label>
            <label class="ag-form-grid__wide">Description<textarea class="ag-input" name="description" rows="3" maxlength="255" required><c:out value="${garantieModifiee.description}"/></textarea></label>
            <div class="ag-form-grid__wide ag-actions"><button class="ag-btn ag-btn--primary" type="submit">Enregistrer</button><c:if test="${not empty garantieModifiee}"><a class="ag-btn ag-btn--outline" href="${ctx}/admin/garanties">Annuler</a></c:if></div>
        </form>
    </section>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2><c:out value="${garanties.size()}"/> garanties</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>Nom</th><th>Description</th><th>Contrats</th><th>Actions</th></tr></thead><tbody>
        <c:forEach items="${garanties}" var="g"><tr><td class="ag-strong"><c:out value="${g.name}"/></td><td><c:out value="${g.description}"/></td><td><c:out value="${empty compteurs[g.id] ? 0 : compteurs[g.id]}"/></td><td><div class="ag-actions"><a class="ag-btn ag-btn--outline" href="${ctx}/admin/garanties?edit=${g.id}">Modifier</a><form method="post" action="${ctx}/admin/garanties" onsubmit="return confirm('Supprimer cette garantie ?')"><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${g.id}"><button class="ag-btn ag-btn--outline-primary" type="submit">Supprimer</button></form></div></td></tr></c:forEach>
        <c:if test="${empty garanties}"><tr><td colspan="4" class="ag-empty">Aucune garantie configurée.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
