<%--
  client/sinistre-form.jsp
  Servlet : ClientSinistreFormServlet
    GET  /client/sinistres/nouveau[?contratId=12]  -> affiche ce formulaire
    POST /client/sinistres                         -> valide, enregistre, redirige vers /client/sinistres
  La servlet POST doit porter @MultipartConfig (envoi de fichiers) et TOUT revérifier :
  contrat appartenant au client et ACTIF, date non future, montant > 0, description non vide,
  type de fichier (PDF/JPG/PNG) et taille.

  Attributs de requête :
    contratsActifs      : List<Contrat>  champs : id, numero, typeAssurance.nom
    typesSinistre       : List<String ou enum>  valeurs proposées (Dégâts des eaux, Vol, Incendie, Accident...)
    form                : Map<String,String>  valeurs saisies (après erreur) : contratId, typeSinistre,
                          dateSinistre (aaaa-mm-jj), montantEstime, description
                          Au premier affichage, la servlet peut y mettre contratId depuis le paramètre d'URL.
    erreurs             : Map<String,String>  erreurs par champ : contratId, typeSinistre, dateSinistre,
                          montantEstime, description, pieces (+ clé global)
    historiqueSinistres : List<Sinistre>  derniers sinistres du client : numero, dateSinistre, typeSinistre, statut
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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

        <form class="ag-card ag-form ag-col-main" style="padding:24px" action="${ctx}/client/sinistres" method="post" enctype="multipart/form-data" novalidate>

            <c:if test="${not empty erreurs.global}">
                <div class="ag-alert-error" role="alert"><c:out value="${erreurs.global}"/></div>
            </c:if>
            <c:if test="${not empty erreurs and empty erreurs.global}">
                <div class="ag-alert-error" role="alert">Le formulaire contient des erreurs : corrigez les champs signalés avant d'envoyer.</div>
            </c:if>

            <div class="ag-form-grid">
                <t:selectField id="contratId" name="contratId" label="Contrat concerné" error="${erreurs.contratId}" required="true">
                    <option value="">Choisir un contrat…</option>
                    <c:forEach items="${contratsActifs}" var="ct">
                        <option value="${ct.id}" ${form.contratId eq ct.id.toString() ? 'selected' : ''}><c:out value="${ct.numero}"/> · <c:out value="${ct.typeAssurance.nom}"/></option>
                    </c:forEach>
                </t:selectField>

                <t:selectField id="typeSinistre" name="typeSinistre" label="Type de sinistre" error="${erreurs.typeSinistre}" required="true">
                    <option value="">Choisir un type…</option>
                    <c:forEach items="${typesSinistre}" var="ts">
                        <option value="${ts}" ${form.typeSinistre eq ts.toString() ? 'selected' : ''}>${ts}</option>
                    </c:forEach>
                </t:selectField>

                <t:field id="dateSinistre" name="dateSinistre" label="Date du sinistre" type="date"
                         value="${form.dateSinistre}" error="${erreurs.dateSinistre}" required="true"/>

                <t:field id="montantEstime" name="montantEstime" label="Montant estimé (€)" type="number" min="0.01" step="0.01"
                         value="${form.montantEstime}" error="${erreurs.montantEstime}" required="true"/>
            </div>

            <div class="ag-field">
                <label for="description">Description</label>
                <textarea class="ag-textarea${not empty erreurs.description ? ' is-invalid' : ''}" id="description" name="description" rows="5" maxlength="2000" required
                          <c:if test="${not empty erreurs.description}">aria-invalid="true" aria-describedby="description-err"</c:if>><c:out value="${form.description}"/></textarea>
                <c:if test="${not empty erreurs.description}"><span class="ag-error-text" id="description-err"><c:out value="${erreurs.description}"/></span></c:if>
            </div>

            <div class="ag-field">
                <label for="pieces">Pièces justificatives</label>
                <div class="ag-dropzone">
                    <span>PDF, JPG ou PNG · 5 fichiers maximum.</span>
                    <input id="pieces" name="pieces" type="file" multiple accept=".pdf,.jpg,.jpeg,.png">
                </div>
                <c:if test="${not empty erreurs.pieces}"><span class="ag-error-text"><c:out value="${erreurs.pieces}"/></span></c:if>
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
                    <c:when test="${empty historiqueSinistres}"><p class="ag-empty" style="text-align:left;padding:8px 0">Aucune demande pour le moment.</p></c:when>
                    <c:otherwise>
                        <ul class="ag-history">
                            <c:forEach items="${historiqueSinistres}" var="h">
                                <li>
                                    <span><strong><c:out value="${h.numero}"/></strong><br><span class="ag-muted"><c:out value="${h.typeSinistre}"/> · <t:fmtDate value="${h.dateSinistre}"/></span></span>
                                    <t:statusBadge value="${h.statut}"/>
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
