<%--
  auth/register.jsp
  Servlet attendue : RegisterServlet (GET /register -> affiche cette page, POST /register -> crée le compte)
  Le compte créé a toujours le rôle CLIENT : le rôle n'est JAMAIS lu depuis le formulaire.

  Attributs de requête lus (tous optionnels) :
    erreurs : Map<String,String>  erreurs de validation par champ.
              Clés : prenom, nom, email, telephone, adresse, motDePasse, confirmation, global
    form    : Map<String,String> (ou bean) valeurs saisies à réafficher.
              Clés : prenom, nom, email, telephone, adresse
    (les mots de passe ne sont jamais réaffichés)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Créer un compte"/>
<%@ include file="/WEB-INF/views/layout/public-header.jspf" %>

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
                    <label for="prenom">Prénom</label>
                    <input class="ag-input ${not empty erreurs.prenom ? 'is-invalid' : ''}" id="prenom" name="prenom" type="text"
                           value="<c:out value='${form.prenom}'/>" autocomplete="given-name" required maxlength="60"
                    ${not empty erreurs.prenom ? 'aria-invalid="true" aria-describedby="prenom-err"' : ''}>
                    <c:if test="${not empty erreurs.prenom}"><span class="ag-error-text" id="prenom-err"><c:out value="${erreurs.prenom}"/></span></c:if>
                </div>

                <div class="ag-field">
                    <label for="nom">Nom</label>
                    <input class="ag-input ${not empty erreurs.nom ? 'is-invalid' : ''}" id="nom" name="nom" type="text"
                           value="<c:out value='${form.nom}'/>" autocomplete="family-name" required maxlength="60"
                    ${not empty erreurs.nom ? 'aria-invalid="true" aria-describedby="nom-err"' : ''}>
                    <c:if test="${not empty erreurs.nom}"><span class="ag-error-text" id="nom-err"><c:out value="${erreurs.nom}"/></span></c:if>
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
                    <label for="telephone">Téléphone</label>
                    <input class="ag-input ${not empty erreurs.telephone ? 'is-invalid' : ''}" id="telephone" name="telephone" type="tel"
                           value="<c:out value='${form.telephone}'/>" autocomplete="tel" maxlength="20"
                    ${not empty erreurs.telephone ? 'aria-invalid="true" aria-describedby="telephone-err"' : ''}>
                    <c:if test="${not empty erreurs.telephone}"><span class="ag-error-text" id="telephone-err"><c:out value="${erreurs.telephone}"/></span></c:if>
                </div>

                <div class="ag-field">
                    <label for="adresse">Adresse postale</label>
                    <input class="ag-input ${not empty erreurs.adresse ? 'is-invalid' : ''}" id="adresse" name="adresse" type="text"
                           value="<c:out value='${form.adresse}'/>" autocomplete="street-address" maxlength="200"
                    ${not empty erreurs.adresse ? 'aria-invalid="true" aria-describedby="adresse-err"' : ''}>
                    <c:if test="${not empty erreurs.adresse}"><span class="ag-error-text" id="adresse-err"><c:out value="${erreurs.adresse}"/></span></c:if>
                </div>
            </div>

            <div class="ag-form-grid">
                <div class="ag-field">
                    <label for="motDePasse">Mot de passe</label>
                    <input class="ag-input ${not empty erreurs.motDePasse ? 'is-invalid' : ''}" id="motDePasse" name="motDePasse" type="password"
                           autocomplete="new-password" required minlength="8"
                           aria-describedby="${not empty erreurs.motDePasse ? 'mdp-err' : 'mdp-aide'}"
                    ${not empty erreurs.motDePasse ? 'aria-invalid="true"' : ''}>
                    <c:choose>
                        <c:when test="${not empty erreurs.motDePasse}"><span class="ag-error-text" id="mdp-err"><c:out value="${erreurs.motDePasse}"/></span></c:when>
                        <c:otherwise><span class="ag-muted" id="mdp-aide" style="font-size:13px">8 caractères minimum.</span></c:otherwise>
                    </c:choose>
                </div>

                <div class="ag-field">
                    <label for="confirmation">Confirmer le mot de passe</label>
                    <input class="ag-input ${not empty erreurs.confirmation ? 'is-invalid' : ''}" id="confirmation" name="confirmation" type="password"
                           autocomplete="new-password" required minlength="8"
                    ${not empty erreurs.confirmation ? 'aria-invalid="true" aria-describedby="confirmation-err"' : ''}>
                    <c:if test="${not empty erreurs.confirmation}"><span class="ag-error-text" id="confirmation-err"><c:out value="${erreurs.confirmation}"/></span></c:if>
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

<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>
