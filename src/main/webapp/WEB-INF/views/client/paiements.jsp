<%--
  client/paiements.jsp  -  Servlet : ClientPaiementsServlet  (GET /client/paiements[?page=2])

  Attributs de requête :
    echeances       : List<Paiement>  échéances à venir (statut EN_ATTENTE) : date, montant, statut, contrat.numero,
                                      contrat.typeAssurance.nom
    paiements       : List<Paiement>  historique de la page courante : date, montant, modePaiement, statut,
                                      contrat.numero, contrat.typeAssurance.nom
    pageCourante    : int   numéro de la page (à partir de 1)
    nbPages         : int   nombre total de pages
    totalPaiements  : int   nombre total de paiements dans l'historique
    Statuts de paiement attendus : PAYE, EN_ATTENTE, EN_RETARD
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Mes paiements"/>
<c:set var="activeMenu" value="paiements"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Mes paiements</h1>
            <p>Vos échéances à venir et l'historique de vos règlements.</p>
        </div>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-card ag-card--table">
        <h2>Échéances à venir</h2>
        <c:choose>
            <c:when test="${empty echeances}"><p class="ag-empty">Aucune échéance à venir.</p></c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table" style="min-width:480px">
                        <thead><tr><th>Date</th><th>Contrat</th><th>Montant</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach items="${echeances}" var="e">
                            <tr>
                                <td><t:fmtDate value="${e.date}"/></td>
                                <td><c:out value="${e.contrat.numero}"/> · <c:out value="${e.contrat.typeAssurance.nom}"/></td>
                                <td class="ag-strong"><t:money value="${e.montant}"/></td>
                                <td><t:statusBadge value="${e.statut}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="ag-card ag-card--table">
        <h2>Historique des paiements</h2>
        <c:choose>
            <c:when test="${empty paiements}"><p class="ag-empty">Aucun paiement enregistré.</p></c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table" style="min-width:620px">
                        <thead><tr><th>Date</th><th>Contrat</th><th>Montant</th><th>Mode de paiement</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach items="${paiements}" var="p">
                            <tr>
                                <td><t:fmtDate value="${p.date}"/></td>
                                <td><c:out value="${p.contrat.numero}"/> · <c:out value="${p.contrat.typeAssurance.nom}"/></td>
                                <td class="ag-strong"><t:money value="${p.montant}"/></td>
                                <td><c:out value="${p.modePaiement}"/></td>
                                <td><t:statusBadge value="${p.statut}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <t:pagination current="${pageCourante}" totalPages="${nbPages}" total="${totalPaiements}" baseUrl="${ctx}/client/paiements?"/>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
