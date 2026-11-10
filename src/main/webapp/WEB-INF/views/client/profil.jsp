<%--
  client/profil.jsp
  Servlet : ClientProfilServlet
    GET  /client/profil                 -> affiche la page
    POST /client/profil                 -> met à jour les informations personnelles
    POST /client/profil/mot-de-passe    -> change le mot de passe
  Après un POST réussi : redirect vers GET /client/profil avec un message de succès.

  Attributs de requête :
    client     : Client  champs : prenom, nom, email, telephone, adresse
    form       : Map<String,String>  valeurs saisies après erreur sur le formulaire d'informations
    erreurs    : Map<String,String>  erreurs du formulaire d'informations (prenom, nom, email, telephone, adresse, global)
    erreursMdp : Map<String,String>  erreurs du formulaire mot de passe (ancienMotDePasse, nouveauMotDePasse, confirmation, global)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="Mon profil"/>
<c:set var="activeMenu" value="profil"/>
<c:set var="src" value="${empty form ? client : form}"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Mon profil</h1>
            <p>Modifiez vos informations personnelles et votre mot de passe.</p>
        </div>
    </header>

    <%@ include file="/WEB-INF/views/layout/flash.jspf" %>

    <form class="ag-card ag-form" style="padding:24px" action="${ctx}/client/profil" method="post" novalidate>
        <h2 style="margin:0">Informations personnelles</h2>

        <c:if test="${not empty erreurs.global}">
            <div class="ag-alert-error" role="alert"><c:out value="${erreurs.global}"/></div>
        </c:if>
        <c:if test="${not empty erreurs and empty erreurs.global}">
            <div class="ag-alert-error" role="alert">Le formulaire contient des erreurs : corrigez les champs signalés.</div>
        </c:if>

        <div class="ag-form-grid">
            <t:field id="prenom" name="prenom" label="Prénom" value="${src.prenom}" error="${erreurs.prenom}" required="true" autocomplete="given-name" maxlength="60"/>
            <t:field id="nom" name="nom" label="Nom" value="${src.nom}" error="${erreurs.nom}" required="true" autocomplete="family-name" maxlength="60"/>
            <t:field id="email" name="email" label="Adresse e-mail" type="email" value="${src.email}" error="${erreurs.email}" required="true" autocomplete="email" maxlength="120"/>
            <t:field id="telephone" name="telephone" label="Téléphone" type="tel" value="${src.telephone}" error="${erreurs.telephone}" autocomplete="tel" maxlength="20"/>
        </div>
        <t:field id="adresse" name="adresse" label="Adresse postale" value="${src.adresse}" error="${erreurs.adresse}" autocomplete="street-address" maxlength="200"/>

        <div class="ag-form-footer">
            <button class="ag-btn ag-btn--primary" type="submit">Enregistrer</button>
        </div>
    </form>

    <form class="ag-card ag-form" style="padding:24px" action="${ctx}/client/profil/mot-de-passe" method="post" novalidate>
        <h2 style="margin:0">Changer de mot de passe</h2>

        <c:if test="${not empty erreursMdp.global}">
            <div class="ag-alert-error" role="alert"><c:out value="${erreursMdp.global}"/></div>
        </c:if>

        <div class="ag-form-grid">
            <t:field id="ancienMotDePasse" name="ancienMotDePasse" label="Mot de passe actuel" type="password" error="${erreursMdp.ancienMotDePasse}" required="true" autocomplete="current-password"/>
            <div></div>
            <t:field id="nouveauMotDePasse" name="nouveauMotDePasse" label="Nouveau mot de passe" type="password" error="${erreursMdp.nouveauMotDePasse}" required="true" autocomplete="new-password" hint="8 caractères minimum."/>
            <t:field id="confirmation" name="confirmation" label="Confirmer le nouveau mot de passe" type="password" error="${erreursMdp.confirmation}" required="true" autocomplete="new-password"/>
        </div>

        <div class="ag-form-footer">
            <button class="ag-btn ag-btn--dark" type="submit">Modifier le mot de passe</button>
        </div>
    </form>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
