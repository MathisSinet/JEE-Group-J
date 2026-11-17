<%--
  client/contrats.jsp  -  Servlet : ClientContratsServlet  (GET /client/contrats[?statut=ACTIF])

  Attributs de requête :
    contrats : List<Contrat>  contrats du client, déjà filtrés par le paramètre "statut" s'il est présent
               champs : id, numero, typeAssurance.nom, dateDebut, dateFin, prime, statut
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Mes contrats"/>
<c:set var="activeMenu" value="contrats"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Mes contrats</h1>
            <p>Consultez vos contrats d'assurance et leur statut.</p>
        </div>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <form class="ag-filters" action="${ctx}/client/contrats" method="get">
        <div class="ag-field">
            <label for="statut">Statut</label>
            <select class="ag-select" id="statut" name="statut">
                <option value="">Tous</option>
                <c:forEach items="${['EN_ATTENTE','ACTIF','SUSPENDU','EXPIRE','RESILIE']}" var="s">
                    <option value="${s}" ${param.statut eq s ? 'selected' : ''}>${s eq 'RESILIE' ? 'RÉSILIÉ' : s}</option>
                </c:forEach>
            </select>
        </div>
        <button class="ag-btn ag-btn--dark" type="submit">Filtrer</button>
    </form>

    <section class="ag-card ag-card--table">
        <c:choose>
            <c:when test="${empty contracts}">
                <p class="ag-empty">Aucun contrat ne correspond à votre recherche.</p>
            </c:when>
            <c:otherwise>
                <div class="ag-table-wrap">
                    <table class="ag-table">
                        <thead>
                        <tr><th>N° contrat</th><th>Type</th><th>Début</th><th>Fin</th><th>Prime</th><th>Statut</th><th><span class="ag-sr-only">Action</span></th></tr>
                        </thead>
                        <tbody>

                        <c:forEach items="${contracts}" var="contract">
                            <tr>
                                <td class="ag-strong">
                                    <c:out value="${contract.contractNumber}"/>
                                </td>
                                <td>
                                    <c:out value="${contract.insuranceType}"/>
                                </td>
                                <td>
                                    <t:fmtDate value="${contract.startDate}"/>
                                </td>
                                <td>
                                    <t:fmtDate value="${contract.endDate}"/>
                                </td>
                                <td>
                                    <t:money value="${contract.premium}"/>
                                </td>
                                <td>
                                    <t:statusBadge value="${contract.status}"/>
                                </td>
                                <td>
                                    <a class="ag-link"
                                       href="${ctx}/client/contrats/detail?id=${contract.id}">
                                        Voir
                                    </a>
                                </td>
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
