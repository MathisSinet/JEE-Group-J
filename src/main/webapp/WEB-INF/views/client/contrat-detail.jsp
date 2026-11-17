<%--
  client/contrat-detail.jsp  -  Servlet : ClientContratDetailServlet  (GET /client/contrats/detail?id=12)
  La servlet doit vérifier que le contrat appartient bien au client connecté (sinon 403/404).

  Attributs de requête :
    contrat    : Contrat  champs : id, numero, typeAssurance.nom, dateDebut, dateFin, prime, statut,
                          garanties (List<Garantie> : nom, description)
    payments  : List<Paiement>  payments du contrat : date, montant, modePaiement, statut
    sinistres  : List<Sinistre>  sinistres du contrat : id, numero, dateSinistre, typeSinistre, statut
--%>
<%--@elvariable id="payments" type="java.util.List" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
            <a class="ag-btn ag-btn--primary" href="${ctx}/client/sinistres/nouveau?contratId=${contract.id}">Déclarer un sinistre</a>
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
            <c:when test="${empty contrat.garanties}"><p class="ag-empty">Aucune garantie associée à ce contrat.</p></c:when>
            <c:otherwise>
                <ul class="ag-list">
                    <c:forEach items="${contrat.garanties}" var="g">
                        <li><strong><c:out value="${g.nom}"/></strong><span class="ag-muted"><c:out value="${g.description}"/></span></li>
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
                            <c:forEach items="${payments}" var="p">
                                <tr>
                                    <td><t:fmtDate value="${p.date}"/></td>
                                    <td><t:money value="${p.amount}"/></td>
                                    <td><c:out value="${p.method}"/></td>
                                    <td><t:statusBadge value="${p.status}"/></td>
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
                <c:when test="${empty sinistres}"><p class="ag-empty">Aucun sinistre déclaré sur ce contrat.</p></c:when>
                <c:otherwise>
                    <div class="ag-table-wrap">
                        <table class="ag-table" style="min-width:420px">
                            <thead><tr><th>N°</th><th>Date</th><th>Type</th><th>Statut</th><th><span class="ag-sr-only">Action</span></th></tr></thead>
                            <tbody>
                            <c:forEach items="${sinistres}" var="s">
                                <tr>
                                    <td class="ag-strong"><c:out value="${s.numero}"/></td>
                                    <td><t:fmtDate value="${s.dateSinistre}"/></td>
                                    <td><c:out value="${s.typeSinistre}"/></td>
                                    <td><t:statusBadge value="${s.statut}"/></td>
                                    <td><a class="ag-link" href="${ctx}/client/sinistres/detail?id=${s.id}">Voir</a></td>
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
