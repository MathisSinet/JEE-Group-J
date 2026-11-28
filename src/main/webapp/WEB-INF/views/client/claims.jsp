<%--
  client/claims.jsp  -  Servlet : ClientClaimServlet  (GET /client/claims)

  Attributs de requête :
    claims : List<ClaimDTO>  tous les sinistres du client (historique des demandes)
                champs : id, date, claimType, contrat.contractNumber, estimatedDeductible, status
--%>
<%--@elvariable id="claims" type="java.util.List<fr.cytech.jeegroupj.dto.ClaimDTO>"--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Mes sinistres"/>
<c:set var="activeMenu" value="sinistres"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Mes sinistres</h1>
            <p>Suivez l'état de vos déclarations et consultez leur historique.</p>
        </div>
        <a class="ag-btn ag-btn--primary" href="${ctx}/client/claim-form">Déclarer un sinistre</a>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-card ag-card--table">
        <c:choose>
            <c:when test="${empty claims}">
                <p class="ag-empty">Vous n'avez déclaré aucun sinistre.</p>
            </c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table ag-table--wide">
                        <thead>
                        <tr>
                            <th>N° sinistre</th>
                            <th>Date</th>
                            <th>Type</th>
                            <th>Contrat</th>
                            <th>Montant estimé</th>
                            <th>Statut</th>
                            <%--th><span class="ag-sr-only">Action</span></th--%>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${claims}" var="s">
                            <tr>
                                <td class="ag-strong"><c:out value="${s.id}"/></td>
                                <td><t:fmtDate value="${s.date}"/></td>
                                <td><c:out value="${s.claimType}"/></td>
                                <td><c:out value="${s.contract.contractNumber}"/></td>
                                <td><t:money value="${s.estimatedDeductible}"/></td>
                                <td><t:statusBadge value="${s.status}"/></td>
                                <%--td><a class="ag-link" href="${ctx}/client/claims/detail?id=${s.id}">Détails</a></td--%>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
