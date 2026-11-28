<%--
  client/payments.jsp  -  Servlet : ClientPaiementsServlet  (GET /client/payments[?page=2])

  Attributs de requête :
    nextPayments    : List<Payment>  échéances à venir (statut EN_ATTENTE) : date, montant, statut, contrat.numero,
                                      contrat.typeAssurance.nom
    prevPayments    : List<Payment>  historique de la page courante : date, montant, modePaiement, statut,
                                      contrat.numero, contrat.typeAssurance.nom
    currentPage     : int   numéro de la page (à partir de 1)
    nbPages         : int   nombre total de pages
    total           : int   nombre total de paiements dans l'historique
    Statuts de paiement attendus : PAYE, EN_ATTENTE, EN_RETARD
--%>
<%--@elvariable id="nextPayments" type="java.util.List<fr.cytech.jeegroupj.dto.PaymentDTO>"--%>
<%--@elvariable id="prevPayments" type="java.util.List<fr.cytech.jeegroupj.dto.PaymentDTO>"--%>
<%--@elvariable id="currentPage" type="int"--%>
<%--@elvariable id="nbPages" type="int"--%>
<%--@elvariable id="total" type="int"--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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
            <c:when test="${empty nextPayments}"><p class="ag-empty">Aucune échéance à venir.</p></c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table" style="min-width:480px">
                        <thead><tr><th>Date</th><th>Contrat</th><th>Montant</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach items="${nextPayments}" var="e">
                            <tr>
                                <td><t:fmtDate value="${e.dueDate}"/></td>
                                <td><c:out value="${e.contract.contractNumber}"/> · <c:out value="${e.contract.insuranceType}"/></td>
                                <td class="ag-strong"><t:money value="${e.amount}"/></td>
                                <td><t:statusBadge value="${e.status}"/></td>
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
            <c:when test="${empty prevPayments}"><p class="ag-empty">Aucun paiement enregistré.</p></c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table" style="min-width:620px">
                        <thead><tr><th>Date</th><th>Contrat</th><th>Montant</th><th>Mode de paiement</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach items="${prevPayments}" var="p">
                            <tr>
                                <td><t:fmtDate value="${p.date}"/></td>
                                <td><c:out value="${p.contract.contractNumber}"/> · <c:out value="${p.contract.insuranceType}"/></td>
                                <td class="ag-strong"><t:money value="${p.amount}"/></td>
                                <td><c:out value="${p.method}"/></td>
                                <td><t:statusBadge value="${p.status}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <t:pagination current="${currentPage}" totalPages="${nbPages}" total="${total}" baseUrl="${ctx}/client/payments?"/>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
