<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% request.setAttribute("pageTitle", "Accueil"); %>
<%@ include file="/WEB-INF/views/layout/public-header.jspf" %>

<section style="background: linear-gradient(rgba(21,32,43,.75), rgba(21,32,43,.75)),
        url('${pageContext.request.contextPath}/img/hero.jpg') center/cover no-repeat;
        color: #fff; padding: 6rem 0;">
    <div class="container">
        <h1 class="fw-bold display-5">Vos contrats, vos garanties et vos sinistres au même endroit.</h1>
        <p class="mt-3 fs-5" style="color: #c5cdd8; max-width: 36rem;">
            Consultez vos contrats, déclarez un sinistre en quelques minutes
            et posez vos questions à l'assistant.
        </p>
        <div class="mt-4 d-flex gap-2 flex-wrap">
            <a class="btn btn-primary btn-lg" href="${pageContext.request.contextPath}/register">Créer un compte</a>
            <a class="btn btn-outline-light btn-lg" href="${pageContext.request.contextPath}/login">Se connecter</a>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>