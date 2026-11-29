<%--
  client/claim-detail.jsp  -  Servlet : ClientClaimDetailServlet  (GET /client/claims/detail?id=12)
  La servlet doit vérifier que le sinistre appartient bien au client connecté (sinon 403/404).

  Attributs de requête :
    claim     : ClaimDTO         champs : id, date, description, estimatedDeductible, status, contract, claimType
    contract  : ContractSummary  champs : id, contractNumber, insuranceType, startDate, endDate, premium, status
    coverages : List<Coverage>   garanties du contrat : nom, description
--%>
<%--@elvariable id="claim" type="fr.cytech.jeegroupj.dto.ClaimDTO"--%>
<%--@elvariable id="contract" type="fr.cytech.jeegroupj.dto.ContractSummary"--%>
<%--@elvariable id="coverages" type="java.util.List<fr.cytech.jeegroupj.model.Coverage>"--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Sinistre ${claim.id}"/>
<c:set var="activeMenu" value="sinistres"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <p class="ag-breadcrumb"><a href="${ctx}/client/claims">Mes sinistres</a> / <c:out value="${claim.id}"/></p>
            <h1>Sinistre <c:out value="${claim.id}"/> <t:statusBadge value="${claim.status}"/></h1>
        </div>
        <div style="display:flex;gap:12px;flex-wrap:wrap">
            <a class="ag-btn ag-btn--outline" href="${ctx}/client/claims">Retour à la liste</a>
            <c:if test="${not empty contract}">
                <a class="ag-btn ag-btn--primary" href="${ctx}/client/contrats/detail?id=${contract.id}">Consulter le contrat</a>
            </c:if>
        </div>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <section class="ag-card">
        <h2>Suivi du dossier</h2>
        <c:choose>
            <c:when test="${claim.status eq 'REFUSE'}">
                <div class="ag-alert-error" role="alert" style="margin-bottom:16px">
                    Ce sinistre a été <strong>refusé</strong> après examen de votre dossier.
                </div>
            </c:when>
            <c:otherwise>
                <t:sinistreStepper statut="${claim.status}" dateDeclaration="${claim.date}"/>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="ag-card">
        <h2>Informations du sinistre</h2>
        <dl class="ag-dl">
            <div><dt>Type de sinistre</dt><dd><c:out value="${claim.claimType}"/></dd></div>
            <div><dt>Date de survenance</dt><dd><t:fmtDate value="${claim.date}"/></dd></div>
            <div><dt>Montant estimé</dt><dd><t:money value="${claim.estimatedDeductible}"/></dd></div>
            <div><dt>Statut actuel</dt><dd><t:statusBadge value="${claim.status}"/></dd></div>
        </dl>
        <div style="margin-top:20px;padding-top:16px;border-top:1px solid #E8EAF0">
            <h3 style="font-size:16px;font-weight:600;margin:0 0 8px">Description</h3>
            <p style="margin:0;line-height:1.6;color:#333;white-space:pre-wrap;"><c:out value="${claim.description}"/></p>
        </div>
    </section>

    <div class="ag-row">
        <section class="ag-card" style="flex:1 1 380px;min-width:0">
            <h2>Contrat associé</h2>
            <c:choose>
                <c:when test="${empty contract}">
                    <p class="ag-empty">Aucun contrat associé.</p>
                </c:when>
                <c:otherwise>
                    <dl class="ag-dl">
                        <div><dt>Numéro de contrat</dt><dd><a class="ag-link" href="${ctx}/client/contrats/detail?id=${contract.id}"><c:out value="${contract.contractNumber}"/></a></dd></div>
                        <div><dt>Type d'assurance</dt><dd><c:out value="${contract.insuranceType}"/></dd></div>
                        <div><dt>Période de couverture</dt><dd><t:fmtDate value="${contract.startDate}"/> au <t:fmtDate value="${contract.endDate}"/></dd></div>
                        <div><dt>Prime</dt><dd><t:money value="${contract.premium}"/></dd></div>
                        <div><dt>Statut du contrat</dt><dd><t:statusBadge value="${contract.status}"/></dd></div>
                    </dl>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="ag-card" style="flex:1 1 380px;min-width:0">
            <h2>Garanties du contrat</h2>
            <c:choose>
                <c:when test="${empty coverages}">
                    <p class="ag-empty">Aucune garantie associée à ce contrat.</p>
                </c:when>
                <c:otherwise>
                    <ul class="ag-list">
                        <c:forEach items="${coverages}" var="coverage">
                            <li>
                                <strong><c:out value="${coverage.name}"/></strong>
                                <span class="ag-muted"><c:out value="${coverage.description}"/></span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
