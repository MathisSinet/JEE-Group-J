<%--
  client/contrat-detail.jsp  -  Servlet : ClientContratDetailServlet  (GET /client/contrats/detail?id=12)
  La servlet doit vérifier que le contrat appartient bien au client connecté (sinon 403/404).

  Attributs de requête :
    contract    : Contrat  champs : id, numero, typeAssurance.nom, dateDebut, dateFin, prime, statut,
                          garanties (List<Garantie> : nom, description)
    payments  : List<Paiement>  payments du contrat : date, montant, modePaiement, statut
    sinistres  : List<Sinistre>  sinistres du contrat : id, numero, dateSinistre, typeSinistre, statut
--%>
<%--@elvariable id="contract" type="fr.cytech.jeegroupj.dto.ContractSummary" --%>
<%--@elvariable id="payments" type="java.util.List<fr.cytech.jeegroupj.model.Payment>" --%>
<%--@elvariable id="claims" type="java.util.List<fr.cytech.jeegroupj.model.Claim>" --%>
<%--@elvariable id="coverages" type="java.util.List<fr.cytech.jeegroupj.model.Coverage>" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Contrat ${contract.contractNumber}"/>
<c:set var="activeMenu" value="contrats"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <p class="ag-breadcrumb"><a href="${ctx}/client/contrats">Mes contrats</a> / <c:out value="${contract.contractNumber}"/></p>
            <h1>Contrat <c:out value="${contract.contractNumber}"/> <t:statusBadge value="${contract.status}"/></h1>
        </div>
        <c:if test="${contract.status eq 'ACTIF'}">
            <a class="ag-btn ag-btn--primary" href="${ctx}/client/claim-form?contratId=${contract.id}">Déclarer un sinistre</a>
        </c:if>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-card">
        <h2>Informations</h2>
        <dl class="ag-dl">
            <div><dt>Type d'assurance</dt><dd><c:out value="${contract.insuranceType}"/></dd></div>
            <div><dt>Date de début</dt><dd><t:fmtDate value="${contract.startDate}"/></dd></div>
            <div><dt>Date de fin</dt><dd><t:fmtDate value="${contract.endDate}"/></dd></div>
            <div><dt>Prime</dt><dd><t:money value="${contract.premium}"/></dd></div>
        </dl>
    </section>

        <section class="ag-card">
            <h2>Garanties</h2>
            <c:choose>
                <c:when test="${empty coverages}">
                    <p class="ag-empty">
                        Aucune garantie associée à ce contrat.
                    </p>
                </c:when>
                <c:otherwise>
                    <ul class="ag-list">
                        <c:forEach items="${coverages}" var="coverage">
                            <li>
                                <strong>
                                    <c:out value="${coverage.name}"/>
                                </strong>
                                <span class="ag-muted">
                            <c:out value="${coverage.description}"/>
                        </span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

    <div class="ag-row">
        <section class="ag-card ag-card--table" style="flex:1 1 380px;min-width:0">
            <h2>Paiements</h2>
            <c:choose>
                <c:when test="${empty payments}"><p class="ag-empty">Aucun paiement pour ce contrat.</p></c:when>
                <c:otherwise>
                    <div class="ag-table-wrap">
                        <table class="ag-table" style="min-width:420px">
                            <thead><tr><th>Date</th><th>Montant</th><th>Mode</th><th>Statut</th></tr></thead>
                            <tbody>

                            <c:forEach items="${payments}" var="payment">
                                <tr>
                                    <td>
                                        <t:fmtDate value="${payment.date}"/>
                                    </td>
                                    <td>
                                        <t:money value="${payment.amount}"/>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${payment.method eq 'TRANSFER'}">
                                                Virement
                                            </c:when>
                                            <c:when test="${payment.method eq 'CHECK'}">
                                                Chèque
                                            </c:when>
                                            <c:when test="${payment.method eq 'CASH'}">
                                                Espèces
                                            </c:when>
                                            <c:otherwise>
                                                Non renseigné
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${payment.status eq 'DONE'}">
                                                <t:statusBadge value="EFFECTUE"/>
                                            </c:when>
                                            <c:when test="${payment.status eq 'LATE'}">
                                                <t:statusBadge value="EN_RETARD"/>
                                            </c:when>
                                            <c:otherwise>
                                                <t:statusBadge value="EN_ATTENTE"/>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>

                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="ag-card ag-card--table" style="flex:1 1 380px;min-width:0">
            <h2>Sinistres liés</h2>
            <c:choose>
                <c:when test="${empty claims}"><p class="ag-empty">Aucun sinistre déclaré sur ce contrat.</p></c:when>
                <c:otherwise>
                    <div class="ag-table-wrap">
                        <table class="ag-table" style="min-width:420px">
                            <thead><tr><th>N°</th><th>Date</th><th>Type</th><th>Statut</th><th><span class="ag-sr-only">Action</span></th></tr></thead>
                            <tbody>

                            <c:forEach items="${claims}" var="claim">
                                <tr>
                                    <td class="ag-strong">
                                        <c:out value="${claim.id}"/>
                                    </td>

                                    <td>
                                        <t:fmtDate value="${claim.date}"/>
                                    </td>

                                    <td>
                                        <c:out value="${claim.claimType.name}"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${claim.status eq 'DECLARED'}">
                                                <t:statusBadge value="DECLARE"/>
                                            </c:when>
                                            <c:when test="${claim.status eq 'ANALYZED'}">
                                                <t:statusBadge value="EN_ANALYSE"/>
                                            </c:when>
                                            <c:when test="${claim.status eq 'ACCEPTED'}">
                                                <t:statusBadge value="ACCEPTE"/>
                                            </c:when>
                                            <c:when test="${claim.status eq 'REFUSED'}">
                                                <t:statusBadge value="REFUSE"/>
                                            </c:when>
                                            <c:otherwise>
                                                <t:statusBadge value="INDEMNISE"/>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a class="ag-link" href="${ctx}/client/claims/detail?id=${claim.id}">Détails</a>
                                    </td>
                                </tr>
                            </c:forEach>

                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
