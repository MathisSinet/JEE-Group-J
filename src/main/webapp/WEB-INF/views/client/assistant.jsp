<%--
  client/assistant.jsp  -  Servlet : ClientAssistantServlet
    GET  /client/assistant            -> affiche cette page
    POST /client/assistant/message    -> reçoit {"message": "..."} et renvoie {"reponse": "..."} (JSON)
  Aucun attribut de requête nécessaire : l'historique de la conversation est géré par chat.js.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Assistant IA"/>
<c:set var="activeMenu" value="assistant"/>
<%@ include file="/WEB-INF/views/layout/public-header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Assistant IA</h1>
            <p>Une question sur vos contrats, vos garanties ou un sinistre ? Posez-la ici.</p>
        </div>
    </header>

    <div style="max-width:760px;width:100%">
        <%@ include file="/WEB-INF/views/components/chat-widget.jspf" %>
        <p class="ag-muted" style="font-size:13px;margin:12px 0 0">Les réponses de l'assistant sont données à titre indicatif. Pour toute décision, référez-vous à votre contrat ou contactez votre agent.</p>
    </div>
</main>

<script src="${ctx}/assets/js/chat.js"></script>
<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>
