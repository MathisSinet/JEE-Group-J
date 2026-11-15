<%--
  client/profile.jsp
  Servlet : client.ProfileServlet
    GET  /client/profile                 -> affiche la page
    POST /client/profile                 -> met à jour les informations personnelles
    POST /client/profile/passwordEdit    -> change le mot de passe
  Après un POST réussi : redirect vers GET /client/profil avec un message de succès.

  Attributs de requête :
    client          : Client  champs : firstname, lastname, email, phone, address
    form            : Map<String,String>  valeurs saisies après erreur sur le formulaire d'informations
    errors          : Map<String,String>  erreurs du formulaire d'informations (firstname, lastname, email, phone, address, global)
    errorsPassword  : Map<String,String>  erreurs du formulaire mot de passe (oldPassword, newPassword, passwordConfirm, global)
--%>
<%--@elvariable id="client" type="fr.cytech.jeegroupj.model.User" --%>
<%--@elvariable id="form" type="java.util.Map" --%>
<%--@elvariable id="errors" type="java.util.Map" --%>
<%--@elvariable id="errorsPassword" type="java.util.Map" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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

    <form class="ag-card ag-form" style="padding:24px" action="${ctx}/client/profile" method="post" novalidate>
        <h2 style="margin:0">Informations personnelles</h2>

        <c:if test="${not empty errors.global}">
            <div class="ag-alert-error" role="alert"><c:out value="${errors.global}"/></div>
        </c:if>
        <c:if test="${not empty errors and empty errors.global}">
            <div class="ag-alert-error" role="alert">Le formulaire contient des erreurs : corrigez les champs signalés.</div>
        </c:if>

        <div class="ag-form-grid">
            <t:field id="firstname" name="firstname" label="Prénom" value="${src.firstname}" error="${errors.firstname}" required="true" autocomplete="given-name" maxlength="60"/>
            <t:field id="lastname" name="lastname" label="Nom" value="${src.lastname}" error="${errors.lastname}" required="true" autocomplete="family-name" maxlength="60"/>
            <t:field id="email" name="email" label="Adresse e-mail" type="email" value="${src.email}" error="${errors.email}" required="true" autocomplete="email" maxlength="120"/>
            <t:field id="phone" name="phone" label="Téléphone" type="tel" value="${src.phone}" error="${errors.phone}" autocomplete="tel" maxlength="20"/>
        </div>
        <t:field id="address" name="address" label="Adresse postale" value="${src.address}" error="${errors.address}" autocomplete="street-address" maxlength="200"/>

        <div class="ag-form-footer">
            <button class="ag-btn ag-btn--primary" type="submit">Enregistrer</button>
        </div>
    </form>

    <form class="ag-card ag-form" style="padding:24px" action="${ctx}/client/profile/passwordEdit" method="post" novalidate>
        <h2 style="margin:0">Changer de mot de passe</h2>

        <c:if test="${not empty errorsPassword.global}">
            <div class="ag-alert-error" role="alert"><c:out value="${errorsPassword.global}"/></div>
        </c:if>

        <div class="ag-form-grid">
            <t:field id="oldPassword" name="oldPassword" label="Mot de passe actuel" type="password" error="${errorsPassword.oldPassword}" required="true" autocomplete="current-password"/>
            <div></div>
            <t:field id="newPassword" name="newPassword" label="Nouveau mot de passe" type="password" error="${errorsPassword.newPassword}" required="true" autocomplete="new-password" hint="8 caractères minimum."/>
            <t:field id="passwordConfirm" name="passwordConfirm" label="Confirmer le nouveau mot de passe" type="password" error="${errorsPassword.passwordConfirm}" required="true" autocomplete="new-password"/>
        </div>

        <div class="ag-form-footer">
            <button class="ag-btn ag-btn--dark" type="submit">Modifier le mot de passe</button>
        </div>
    </form>
</main>

<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
