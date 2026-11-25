<%--
  client/claim-form.jsp
  Servlet : ClientSinistreFormServlet
    GET  /client/claim-form  -> affiche ce formulaire
    POST /client/claim-form  -> valide, enregistre, redirige vers /client/claims
  La servlet POST doit porter @MultipartConfig (envoi de fichiers) et TOUT revérifier :
  contrat appartenant au client et ACTIF, date non future, montant > 0, description non vide,
  type de fichier (PDF/JPG/PNG) et taille.

  Attributs de requête :
    activeContracts     : List<ContractSummary>  champs : id, numero, typeAssurance.nom
    claimTypes          : List<ClaimType>  valeurs proposées (Dégâts des eaux, Vol, Incendie, Accident...)
    form                : Map<String,String>  valeurs saisies (après erreur) : contractId, claimType,
                          date (aaaa-mm-jj), estimatedDeductible, description
                          Au premier affichage, la servlet peut y mettre contractId depuis le paramètre d'URL.
    errors              : Map<String,String>  erreurs par champ : contractId, claimType, date,
                          estimatedDeductible, description, pieces (+ clé global)
    claimHistory        : List<Claim>  derniers sinistres du client : numero, date, claimType, statut
--%>
<%--@elvariable id="activeContracts" type="java.util.List<fr.cytech.jeegroupj.dto.ContractSummary>"--%>
<%--@elvariable id="claimTypes" type="java.util.List<fr.cytech.jeegroupj.model.ClaimType>"--%>
<%--@elvariable id="form" type="java.util.Map"--%>
<%--@elvariable id="errors" type="java.util.Map"--%>
<%--@elvariable id="claimHistory" type="java.util.List<fr.cytech.jeegroupj.model.Claim>"--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Déclarer un sinistre"/>
<c:set var="activeMenu" value="sinistres"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header>
        <p class="ag-breadcrumb"><a href="${ctx}/client/dashboard">Tableau de bord</a> / <a href="${ctx}/client/sinistres">Mes sinistres</a> / Nouvelle déclaration</p>
        <h1 style="margin:0;font-size:28px;font-weight:700">Déclarer un sinistre</h1>
    </header>

    <div class="ag-row">

        <form class="ag-card ag-form ag-col-main" style="padding:24px" action="${ctx}/client/claim-form" method="post"
              enctype="multipart/form-data" novalidate>

            <c:if test="${not empty errors.global}">
                <div class="ag-alert-error" role="alert">
                <c:out value="${errors.global}"/></div>
            </c:if>
            <c:if test="${not empty errors and empty errors.global}">
                <div class="ag-alert-error" role="alert">Le formulaire contient des erreurs : corrigez les champs signalés avant d'envoyer.</div>
            </c:if>

            <div class="ag-form-grid">
                <t:selectField id="contractId" name="contractId" label="Contrat concerné" error="${errors.contractId}" required="true">
                    <option value="">Choisir un contrat…</option>
                    <c:forEach items="${activeContracts}" var="ct">
                        <option value="${ct.id}" ${form.contractId eq ct.id.toString() ? 'selected' : ''}><c:out value="${ct.contractNumber}"/> · <c:out value="${ct.insuranceType}"/></option>
                    </c:forEach>
                </t:selectField>

                <t:selectField id="claimType" name="claimType" label="Type de sinistre" error="${errors.claimType}" required="true">
                    <option value="">Choisir un type…</option>
                    <c:forEach items="${claimTypes}" var="ts">
                        <option value="${ts.id}" ${form.claimType eq ts.id.toString() ? 'selected' : ''}>${ts.name}</option>
                    </c:forEach>
                </t:selectField>

                <t:field id="date" name="date" label="Date du sinistre" type="date"
                         value="${form.date}" error="${errors.date}" required="true"/>

                <t:field id="estimatedDeductible" name="estimatedDeductible" label="Montant estimé (€)" type="number" min="0.01" step="0.01"
                         value="${form.estimatedDeductible}" error="${errors.estimatedDeductible}" required="true"/>
            </div>

            <div class="ag-field">
                <label for="description">Description</label>
                <textarea class="ag-textarea${not empty errors.description ? ' is-invalid' : ''}" id="description" name="description" rows="5" maxlength="2000" required
                          <c:if test="${not empty errors.description}">aria-invalid="true" aria-describedby="description-err"</c:if>><c:out value="${form.description}"/></textarea>
                <c:if test="${not empty errors.description}"><span class="ag-error-text" id="description-err"><c:out value="${errors.description}"/></span></c:if>
            </div>

            <div class="ag-field">
                <label for="pieces">Pièces justificatives</label>
                <div class="ag-dropzone">
                    <span>PDF, JPG ou PNG · 5 fichiers maximum.</span>
                    <input id="pieces" name="pieces" type="file" multiple accept=".pdf,.jpg,.jpeg,.png">
                </div>
                <c:if test="${not empty errors.pieces}"><span class="ag-error-text"><c:out value="${errors.pieces}"/></span></c:if>
            </div>

            <div class="ag-form-footer">
                <a class="ag-btn ag-btn--outline" href="${ctx}/client/sinistres">Annuler</a>
                <button class="ag-btn ag-btn--primary" type="submit">Envoyer la déclaration</button>
            </div>
        </form>

        <aside class="ag-col-side">
            <section class="ag-card">
                <h2>Documents conseillés</h2>
                <ul style="margin:0;padding-left:20px;font-size:14px;line-height:1.7">
                    <li>Photos des dégâts</li>
                    <li>Constat amiable (si un tiers est concerné)</li>
                    <li>Devis ou facture de réparation</li>
                    <li>Dépôt de plainte en cas de vol</li>
                </ul>
            </section>

            <section class="ag-card">
                <h2>Historique de mes demandes</h2>
                <c:choose>
                    <c:when test="${empty claimHistory}"><p class="ag-empty" style="text-align:left;padding:8px 0">Aucune demande pour le moment.</p></c:when>
                    <c:otherwise>
                        <ul class="ag-history">
                            <c:forEach items="${claimHistory}" var="h">
                                <li>
                                    <span><strong><c:out value="${h.id}"/></strong><br><span class="ag-muted"><c:out value="${h.claimType}"/> · <t:fmtDate value="${h.date}"/></span></span>
                                    <t:statusBadge value="${h.status}"/>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </aside>

    </div>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
