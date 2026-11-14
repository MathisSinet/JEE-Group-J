<%--
  client/garanties.jsp  -  Servlet : ClientGarantiesServlet  (GET /client/garanties)

  Attributs de requête :
    contrats : List<Contrat>  contrats du client AVEC leurs garanties déjà chargées
               (attention au chargement paresseux Hibernate : JOIN FETCH ou Hibernate.initialize côté DAO)
               champs : id, numero, typeAssurance.nom, statut, garanties (nom, description)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Mes garanties"/>
<c:set var="activeMenu" value="garanties"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Mes garanties</h1>
            <p>Les couvertures prévues dans chacun de vos contrats.</p>
        </div>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <c:choose>
        <c:when test="${empty contrats}">
            <section class="ag-card"><p class="ag-empty">Vous n'avez pas encore de contrat.</p></section>
        </c:when>
        <c:otherwise>
            <c:forEach items="${contrats}" var="c">
                <section class="ag-card">
                    <div class="ag-card__head">
                        <h2><c:out value="${c.typeAssurance.nom}"/> · <c:out value="${c.numero}"/></h2>
                        <t:statusBadge value="${c.statut}"/>
                    </div>
                    <c:choose>
                        <c:when test="${empty c.garanties}"><p class="ag-empty" style="padding:8px 0;text-align:left">Aucune garantie associée.</p></c:when>
                        <c:otherwise>
                            <ul class="ag-list">
                                <c:forEach items="${c.garanties}" var="g">
                                    <li><strong><c:out value="${g.nom}"/></strong><span class="ag-muted"><c:out value="${g.description}"/></span></li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                    <p style="margin:12px 0 0"><a class="ag-link" href="${ctx}/client/contrats/detail?id=${c.id}">Voir le contrat</a></p>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
