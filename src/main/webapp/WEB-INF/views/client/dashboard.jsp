<%--
  client/dashboard.jsp  -  Servlet : ClientDashboardServlet  (GET /client/dashboard)

  Attributs de requête :
    nbContracts          : int       nombre total de contrats du client
    nbActiveContracts    : int       nombre de contrats au statut ACTIF
    nextPayment          : Paiement  prochaine échéance (nullable) - champs : montant, date, contrat.typeAssurance.nom
    nbClaims             : int       sinistres non clôturés
    claim                : Claim  sinistre à suivre (nullable) - champs : id, numero, typeSinistre, statut,
                                    dateDeclaration, contrat.numero
    contracts            : List<ContractSummary>  les contrats à afficher (5 premiers) - champs : id, numero, typeAssurance.nom,
                                    dateDebut, dateFin, prime, statut
--%>
<%--@elvariable id="nbContracts" type="int" --%>
<%--@elvariable id="nbActiveContracts" type="int" --%>
<%--@elvariable id="nextPayment" type="fr.cytech.jeegroupj.dto.PaymentDTO" --%>
<%--@elvariable id="nbClaims" type="int" --%>
<%--@elvariable id="claim" type="fr.cytech.jeegroupj.dto.ClaimDTO" --%>
<%--@elvariable id="contracts" type="java.util.List<fr.cytech.jeegroupj.dto.ContractSummary>" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Bonjour <c:out value="${sessionScope.userFirstName}"/></h1>
            <p>Voici l'état de vos contrats, paiements et sinistres.</p>
        </div>
        <a class="ag-btn ag-btn--primary" href="${ctx}/client/claim-form">Déclarer un sinistre</a>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-kpis" aria-label="Indicateurs">
        <div class="ag-kpi">
            <div class="ag-kpi__label">Contrats actifs</div>
            <div class="ag-kpi__value"><c:out value="${nbActiveContracts}"/></div>
            <div class="ag-kpi__hint">sur <c:out value="${nbContracts}"/> contrats</div>
        </div>
        <div class="ag-kpi">
            <div class="ag-kpi__label">Prochaine échéance</div>
            <c:choose>
                <c:when test="${not empty nextPayment}">
                    <div class="ag-kpi__value"><t:money value="${nextPayment.amount}"/></div>
                    <div class="ag-kpi__hint">le <t:fmtDate value="${nextPayment.dueDate}"/> · <c:out value="${nextPayment.contract.insuranceType}"/></div>
                </c:when>
                <c:otherwise>
                    <div class="ag-kpi__value">—</div>
                    <div class="ag-kpi__hint">Aucune échéance à venir</div>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="ag-kpi">
            <div class="ag-kpi__label">Sinistres en cours</div>
            <div class="ag-kpi__value"><c:out value="${nbClaims}"/></div>
            <div class="ag-kpi__hint">
                <c:choose>
                    <c:when test="${not empty claim}"><c:out value="${claim.id}"/> · <c:out value="${claim.status}"/></c:when>
                    <c:otherwise>Aucun sinistre en cours</c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>

    <div class="ag-row">
        <div class="ag-col-main">

            <section class="ag-card ag-card--table">
                <div class="ag-card__head">
                    <h2>Mes contrats</h2>
                    <a class="ag-link" href="${ctx}/client/contrats">Voir tous mes contrats</a>
                </div>
                <c:choose>
                    <c:when test="${empty contracts}">
                        <p class="ag-empty">Vous n'avez pas encore de contrat.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="ag-table-wrap">
                            <table class="ag-table">
                                <thead>
                                <tr><th>N° contrat</th><th>Type</th><th>Période</th><th>Prime</th><th>Statut</th><th><span class="ag-sr-only">Action</span></th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${contracts}" var="c">
                                    <tr>
                                        <td class="ag-strong"><c:out value="${c.contractNumber}"/></td>
                                        <td><c:out value="${c.insuranceType}"/></td>
                                        <td><t:fmtDate value="${c.startDate}"/> – <t:fmtDate value="${c.endDate}"/></td>
                                        <td><t:money value="${c.premium}"/></td>
                                        <td><t:statusBadge value="${c.status}"/></td>
                                        <td><a class="ag-link" href="${ctx}/client/contrats/detail?id=${c.id}">Voir</a></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>

            <c:if test="${not empty claim}">
                <section class="ag-card">
                    <div class="ag-card__head">
                        <h2>Suivi du sinistre <c:out value="${claim.id}"/></h2>
                        <span class="ag-muted" style="font-size:14px">
              <c:out value="${claim.claimType}"/> · contrat <c:out value="${claim.contract.contractNumber}"/>
              · survenu le <t:fmtDate value="${claim.date}"/>
            </span>
                    </div>
                    <t:sinistreStepper statut="${claim.status}" dateDeclaration="${claim.date}"/>
                    <p style="margin:12px 0 0"><a class="ag-link" href="${ctx}/client/claims/detail?id=${claim.id}">Voir le détail du sinistre</a></p>
                </section>
            </c:if>

        </div>

        <div class="ag-col-side">
            <%@ include file="/WEB-INF/views/components/chat-widget.jspf" %>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
