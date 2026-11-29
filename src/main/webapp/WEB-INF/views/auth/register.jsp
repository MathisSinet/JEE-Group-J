<%--
  auth/register.jsp
  Servlet attendue : RegisterServlet (GET /register -> affiche cette page, POST /register -> crée le compte)
  Le compte créé a toujours le rôle CLIENT : le rôle n'est JAMAIS lu depuis le formulaire.

  Attributs de requête lus (tous optionnels) :
    erreurs : Map<String,String>  erreurs de validation par champ.
              Clés : firstname, lastname, email, phone, address, password, passwordConfirm, global
    form    : Map<String,String> (ou bean) valeurs saisies à réafficher.
              Clés : firstname, lastname, email, phone, address
    (les mots de passe ne sont jamais réaffichés)
--%>
<%--@elvariable id="erreurs" type="java.util.Map<String, String>" --%>
<%--@elvariable id="form" type="java.util.Map<String, String>" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Créer un compte"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body class="ag-body">
<div class="ag-shell">

<div class="ag-auth" style="flex:1 1 100%">

    <%@ include file="/WEB-INF/views/auth/auth-brand.jspf" %>

    <section class="ag-auth__panel">
        <form class="ag-auth__form" style="max-width:520px" action="${ctx}/register" method="post" novalidate>
            <h2>Créer un compte</h2>

            <c:if test="${not empty erreurs.global}">
                <div class="ag-alert-error" role="alert"><c:out value="${erreurs.global}"/></div>
            </c:if>
            <c:if test="${not empty erreurs and empty erreurs.global}">
                <div class="ag-alert-error" role="alert">Le formulaire contient des erreurs : corrigez les champs signalés.</div>
            </c:if>

            <div class="ag-form-grid">
                <div class="ag-field">
                    <label for="firstname">Prénom</label>
                    <input class="ag-input ${not empty erreurs.firstname ? 'is-invalid' : ''}" id="firstname" name="firstname" type="text"
                           value="<c:out value='${form.firstname}'/>" autocomplete="given-name" required maxlength="60"
                    ${not empty erreurs.firstname ? 'aria-invalid="true" aria-describedby="firstname-err"' : ''}>
                    <c:if test="${not empty erreurs.firstname}"><span class="ag-error-text" id="firstname-err"><c:out value="${erreurs.firstname}"/></span></c:if>
                </div>

                <div class="ag-field">
                    <label for="lastname">Nom</label>
                    <input class="ag-input ${not empty erreurs.lastname ? 'is-invalid' : ''}" id="lastname" name="lastname" type="text"
                           value="<c:out value='${form.lastname}'/>" autocomplete="family-name" required maxlength="60"
                    ${not empty erreurs.lastname ? 'aria-invalid="true" aria-describedby="lastname-err"' : ''}>
                    <c:if test="${not empty erreurs.lastname}"><span class="ag-error-text" id="lastname-err"><c:out value="${erreurs.lastname}"/></span></c:if>
                </div>
            </div>

            <div class="ag-field">
                <label for="email">Adresse e-mail</label>
                <input class="ag-input ${not empty erreurs.email ? 'is-invalid' : ''}" id="email" name="email" type="email"
                       value="<c:out value='${form.email}'/>" autocomplete="email" required maxlength="120"
                ${not empty erreurs.email ? 'aria-invalid="true" aria-describedby="email-err"' : ''}>
                <c:if test="${not empty erreurs.email}"><span class="ag-error-text" id="email-err"><c:out value="${erreurs.email}"/></span></c:if>
            </div>

            <div class="ag-form-grid">
                <div class="ag-field">
                    <label for="phone">Téléphone</label>
                    <input class="ag-input ${not empty erreurs.phone ? 'is-invalid' : ''}" id="phone" name="phone" type="tel"
                           value="<c:out value='${form.phone}'/>" autocomplete="tel" maxlength="20"
                    ${not empty erreurs.phone ? 'aria-invalid="true" aria-describedby="phone-err"' : ''}>
                    <c:if test="${not empty erreurs.phone}"><span class="ag-error-text" id="phone-err"><c:out value="${erreurs.phone}"/></span></c:if>
                </div>

                <div class="ag-field">
                    <label for="address">Adresse postale</label>
                    <input class="ag-input ${not empty erreurs.address ? 'is-invalid' : ''}" id="address" name="address" type="text"
                           value="<c:out value='${form.address}'/>" autocomplete="street-address" maxlength="200"
                    ${not empty erreurs.address ? 'aria-invalid="true" aria-describedby="address-err"' : ''}>
                    <c:if test="${not empty erreurs.address}"><span class="ag-error-text" id="address-err"><c:out value="${erreurs.address}"/></span></c:if>
                </div>
            </div>

            <div class="ag-form-grid">
                <div class="ag-field">
                    <label for="password">Mot de passe</label>
                    <input class="ag-input ${not empty erreurs.password ? 'is-invalid' : ''}" id="password" name="password" type="password"
                           autocomplete="new-password" required minlength="8"
                           aria-describedby="${not empty erreurs.password ? 'mdp-err' : 'mdp-aide'}"
                    ${not empty erreurs.password ? 'aria-invalid="true"' : ''}>
                    <c:choose>
                        <c:when test="${not empty erreurs.password}"><span class="ag-error-text" id="mdp-err"><c:out value="${erreurs.password}"/></span></c:when>
                        <c:otherwise><span class="ag-muted" id="mdp-aide" style="font-size:13px">8 caractères minimum.</span></c:otherwise>
                    </c:choose>
                </div>

                <div class="ag-field">
                    <label for="passwordConfirm">Confirmer le mot de passe</label>
                    <input class="ag-input ${not empty erreurs.passwordConfirm ? 'is-invalid' : ''}" id="passwordConfirm" name="passwordConfirm" type="password"
                           autocomplete="new-password" required minlength="8"
                    ${not empty erreurs.passwordConfirm ? 'aria-invalid="true" aria-describedby="passwordConfirm-err"' : ''}>
                    <c:if test="${not empty erreurs.passwordConfirm}"><span class="ag-error-text" id="passwordConfirm-err"><c:out value="${erreurs.passwordConfirm}"/></span></c:if>
                </div>
            </div>

            <button class="ag-btn ag-btn--primary ag-btn--block" type="submit">Créer mon compte</button>

            <p style="margin:0;font-size:14px;text-align:center" class="ag-muted">
                Déjà un compte ?
                <a class="ag-link" href="${ctx}/login">Se connecter</a>
            </p>
        </form>
    </section>

</div>

</div>

<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>