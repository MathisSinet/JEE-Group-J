<%--
  auth/login.jsp
  Servlet attendue : LoginServlet (GET /login -> affiche cette page, POST /login -> vérifie les identifiants)

  Attributs de requête lus (tous optionnels) :
    error   : String  message d'erreur (identifiants incorrects, compte suspendu...)
    message  : String  message de succès (ex. "Compte créé, vous pouvez vous connecter.")
    email    : String  e-mail saisi, pour le réafficher après une erreur
--%>
<%--@elvariable id="error" type="java.lang.String" --%>
<%--@elvariable id="message" type="java.lang.String" --%>
<%--@elvariable id="email" type="java.lang.String" --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Connexion"/>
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
        <form class="ag-auth__form" action="${ctx}/login" method="post" novalidate>
            <h2>Connexion</h2>

            <c:if test="${not empty message}">
                <div class="ag-alert-success" role="status"><c:out value="${message}"/></div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="ag-alert-error" role="alert"><c:out value="${error}"/></div>
            </c:if>

            <div class="ag-field">
                <label for="email">Adresse e-mail</label>
                <input class="ag-input" id="email" name="email" type="email"
                       value="<c:out value='${email}'/>"
                       autocomplete="email" required autofocus>
            </div>

            <div class="ag-field">
                <label for="password">Mot de passe</label>
                <input class="ag-input" id="password" name="password" type="password"
                       autocomplete="current-password" required>
            </div>

            <button class="ag-btn ag-btn--primary ag-btn--block" type="submit">Se connecter</button>

            <p style="margin:0;font-size:14px;text-align:center" class="ag-muted">
                Pas encore de compte ?
                <a class="ag-link" href="${ctx}/register">Créer un compte</a>
            </p>
        </form>
    </section>

</div>

</div>

<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>