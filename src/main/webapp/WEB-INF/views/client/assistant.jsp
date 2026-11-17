<%--
  client/assistant.jsp  -  Servlet : ClientAssistantServlet
    GET  /client/assistant            -> affiche cette page
    POST /client/assistant/message    -> reçoit {"message": "..."} et renvoie {"reponse": "..."} (JSON)
  Aucun attribut de requête nécessaire : l'historique de la conversation est géré par chat.js.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Assistant IA"/>
<c:set var="activeMenu" value="assistant"/>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>
<%@ include file="/WEB-INF/views/layout/sidebar-client.jspf" %>

<main class="ag-main">
    <header class="ag-page-header">
        <div>
            <h1>Assistant IA</h1>
            <p>Une question sur vos contrats, vos garanties ou un sinistre ? Posez-la ici.</p>
        </div>
    </header>

    <div style="max-width:900px;width:100%">
        <section id="ag-chat" class="ag-chat" data-endpoint="${ctx}/client/assistant/message" aria-label="Conversation avec l'assistant">
            <div class="ag-chat__head">
                <h2>Assistant AssurGest</h2>
                <p>Posez vos questions sur vos contrats et vos démarches.</p>
            </div>
            <div id="ag-chat-messages" class="ag-chat__messages" aria-live="polite" aria-relevant="additions text">
                <div class="ag-msg ag-msg--bot">Bonjour, comment puis-je vous aider aujourd'hui ?</div>
            </div>
            <div class="ag-chat__suggestions" aria-label="Questions suggérées">
                <button class="ag-btn ag-btn--outline" type="button" data-question="Quelles sont les garanties de mon contrat ?">Mes garanties</button>
                <button class="ag-btn ag-btn--outline" type="button" data-question="Comment déclarer un sinistre ?">Déclarer un sinistre</button>
                <button class="ag-btn ag-btn--outline" type="button" data-question="Comment consulter mes paiements ?">Mes paiements</button>
            </div>
            <form id="ag-chat-form" class="ag-chat__form">
                <label class="ag-sr-only" for="ag-chat-input">Votre question</label>
                <input id="ag-chat-input" class="ag-input" type="text" name="message" placeholder="Écrivez votre question…" autocomplete="off" required>
                <button class="ag-btn ag-btn--primary" type="submit">Envoyer</button>
            </form>
        </section>
        <p class="ag-muted" style="font-size:13px;margin:12px 0 0">Les réponses de l'assistant sont données à titre indicatif. Pour toute décision, référez-vous à votre contrat ou contactez votre agent.</p>
    </div>
</main>

<script src="${ctx}/assets/js/chat.js"></script>
<%@ include file="/WEB-INF/views/layout/client-footer.jspf" %>
