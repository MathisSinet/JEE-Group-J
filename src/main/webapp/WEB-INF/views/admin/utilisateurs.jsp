<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Utilisateurs"/><c:set var="activeMenu" value="utilisateurs"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-admin.jspf" %>
<%--@elvariable id="adminMessage" type="java.lang.String" --%>
<%--@elvariable id="utilisateurs" type="java.util.List<fr.cytech.jeegroupj.model.User>" --%>
<main class="ag-main">
    <header class="ag-page-header"><div><h1>Utilisateurs et rôles</h1><p>Consultez les comptes et attribuez les rôles client, agent ou administrateur.</p></div></header>
    <c:if test="${not empty adminMessage}"><p class="ag-admin-message"><c:out value="${adminMessage}"/></p></c:if>
    <section class="ag-card ag-card--table"><div class="ag-card__head"><h2><c:out value="${utilisateurs.size()}"/> comptes</h2></div><div class="ag-table-wrap"><table class="ag-table"><thead><tr><th>Nom</th><th>Adresse e-mail</th><th>Téléphone</th><th>Rôle et action</th><th>Suppression</th></tr></thead><tbody>
        <c:forEach items="${utilisateurs}" var="u"><tr><td class="ag-strong"><c:out value="${u.firstname} ${u.lastname}"/></td><td><c:out value="${u.email}"/></td><td><c:out value="${u.phone}"/></td><td><form method="post" action="${ctx}/admin/utilisateurs" class="ag-admin-role-form"><input type="hidden" name="userId" value="${u.id}"><select class="ag-input" name="userType" aria-label="Rôle de ${u.firstname} ${u.lastname}"><c:forEach items="${roles}" var="role"><option value="${role}" <c:if test="${u.userType eq role}">selected</c:if>><c:out value="${role}"/></option></c:forEach></select><button class="ag-btn ag-btn--outline" type="submit">Enregistrer</button></form></td>
            <td>
                <c:choose>
                    <c:when test="${u.id eq sessionScope.userId}"><span class="ag-muted">Votre compte</span></c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/admin/utilisateurs" onsubmit="return confirm('Supprimer définitivement ce compte ?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="userId" value="${u.id}">
                            <button class="ag-action ag-action--danger" type="submit" aria-label="Supprimer ${u.firstname} ${u.lastname}">Supprimer</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </td></tr></c:forEach>
        <c:if test="${empty utilisateurs}"><tr><td colspan="5" class="ag-empty">Aucun utilisateur.</td></tr></c:if>
    </tbody></table></div></section>
</main>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
