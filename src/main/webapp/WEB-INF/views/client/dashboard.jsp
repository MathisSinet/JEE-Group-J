<%--
  client/dashboard.jsp  -  Servlet : ClientDashboardServlet  (GET /client/dashboard)

  Attributs de requête :
    nbContrats          : int       nombre total de contrats du client
    nbContratsActifs    : int       nombre de contrats au statut ACTIF
    prochainePaiement   : Paiement  prochaine échéance (nullable) - champs : montant, date, contrat.typeAssurance.nom
    nbSinistresEnCours  : int       sinistres non clôturés
    sinistreEnCours     : Sinistre  sinistre à suivre (nullable) - champs : id, numero, typeSinistre, statut,
                                    dateDeclaration, contrat.numero
    contrats            : List<Contrat>  les contrats à afficher (5 premiers) - champs : id, numero, typeAssurance.nom,
                                    dateDebut, dateFin, prime, statut
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Bonjour <c:out value="${sessionScope.utilisateur.prenom}"/></h1>
            <p>Voici l'état de vos contrats, paiements et sinistres.</p>
        </div>
        <a class="ag-btn ag-btn--primary" href="${ctx}/client/sinistres/nouveau">Déclarer un sinistre</a>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-kpis" aria-label="Indicateurs">
        <div class="ag-kpi">
            <div class="ag-kpi__label">Contrats actifs</div>
            <div class="ag-kpi__value"><c:out value="${nbContratsActifs}"/></div>
            <div class="ag-kpi__hint">sur <c:out value="${nbContrats}"/> contrats</div>
        </div>
        <div class="ag-kpi">
            <div class="ag-kpi__label">Prochaine échéance</div>
            <c:choose>
                <c:when test="${not empty prochainePaiement}">
                    <div class="ag-kpi__value"><t:money value="${prochainePaiement.montant}"/></div>
                    <div class="ag-kpi__hint">le <t:fmtDate value="${prochainePaiement.date}"/> · <c:out value="${prochainePaiement.contrat.typeAssurance.nom}"/></div>
                </c:when>
                <c:otherwise>
                    <div class="ag-kpi__value">—</div>
                    <div class="ag-kpi__hint">Aucune échéance à venir</div>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="ag-kpi">
            <div class="ag-kpi__label">Sinistres en cours</div>
            <div class="ag-kpi__value"><c:out value="${nbSinistresEnCours}"/></div>
            <div class="ag-kpi__hint">
                <c:choose>
                    <c:when test="${not empty sinistreEnCours}"><c:out value="${sinistreEnCours.numero}"/> · <c:out value="${sinistreEnCours.statut}"/></c:when>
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
                    <c:when test="${empty contrats}">
                        <p class="ag-empty">Vous n'avez pas encore de contrat.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="ag-table-wrap">
                            <table class="ag-table">
                                <thead>
                                <tr><th>N° contrat</th><th>Type</th><th>Période</th><th>Prime</th><th>Statut</th><th><span class="ag-sr-only">Action</span></th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${contrats}" var="c">
                                    <tr>
                                        <td class="ag-strong"><c:out value="${c.numero}"/></td>
                                        <td><c:out value="${c.typeAssurance.nom}"/></td>
                                        <td><t:fmtDate value="${c.dateDebut}"/> – <t:fmtDate value="${c.dateFin}"/></td>
                                        <td><t:money value="${c.prime}"/></td>
                                        <td><t:statusBadge value="${c.statut}"/></td>
                                        <td><a class="ag-link" href="${ctx}/client/contrats/detail?id=${c.id}">Voir</a></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>

            <c:if test="${not empty sinistreEnCours}">
                <section class="ag-card">
                    <div class="ag-card__head">
                        <h2>Suivi du sinistre <c:out value="${sinistreEnCours.numero}"/></h2>
                        <span class="ag-muted" style="font-size:14px">
              <c:out value="${sinistreEnCours.typeSinistre}"/> · contrat <c:out value="${sinistreEnCours.contrat.numero}"/>
              · déclaré le <t:fmtDate value="${sinistreEnCours.dateDeclaration}"/>
            </span>
                    </div>
                    <t:sinistreStepper statut="${sinistreEnCours.statut}" dateDeclaration="${sinistreEnCours.dateDeclaration}"/>
                    <p style="margin:12px 0 0"><a class="ag-link" href="${ctx}/client/sinistres/detail?id=${sinistreEnCours.id}">Voir le détail du sinistre</a></p>
                </section>
            </c:if>

        </div>

        <div class="ag-col-side">
            <%@ include file="/WEB-INF/views/components/chat-widget.jspf" %>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
