/* ==========================================================================
   AssurGest - chat.js
   Comportement du widget "Assistant IA" (components/chat-widget.jspf).

   Dialogue avec la servlet indiquée dans data-endpoint :
     POST  {"message": "Où en est mon dernier sinistre ?"}
     ->    {"reponse": "Votre sinistre SN-2026-0087 est en analyse..."}
   La clé d'API de l'IA reste côté serveur : le navigateur ne l'a jamais.
   ========================================================================== */
(function () {
    'use strict';

    var root = document.getElementById('ag-chat');
    if (!root) { return; }

    var endpoint = root.getAttribute('data-endpoint');
    var list = document.getElementById('ag-chat-messages');
    var form = document.getElementById('ag-chat-form');
    var input = document.getElementById('ag-chat-input');
    var submit = form.querySelector('button[type="submit"]');
    var busy = false;

    function addMessage(role, text, extraClass) {
        var div = document.createElement('div');
        div.className = 'ag-msg ag-msg--' + role + (extraClass ? ' ' + extraClass : '');
        div.textContent = text;            // textContent : jamais de HTML injecté
        list.appendChild(div);
        list.scrollTop = list.scrollHeight;
        return div;
    }

    function setBusy(value) {
        busy = value;
        input.disabled = value;
        submit.disabled = value;
    }

    function send(text) {
        text = (text || '').trim();
        if (!text || busy) { return; }

        addMessage('user', text);
        var pending = addMessage('bot', 'L\'assistant réfléchit…', 'ag-msg--pending');
        setBusy(true);

        fetch(endpoint, {
            method: 'POST',
            credentials: 'same-origin',
            headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
            body: JSON.stringify({ message: text })
        })
            .then(function (r) {
                return r.json().catch(function () { return {}; }).then(function (data) {
                    if (!r.ok) {
                        var error = new Error(data.erreur || 'HTTP ' + r.status);
                        error.fromServer = true;
                        throw error;
                    }
                    return data;
                });
            })
            .then(function (data) {
                pending.className = 'ag-msg ag-msg--bot';
                pending.textContent = data.reponse || 'Je n\'ai pas de réponse pour le moment.';
            })
            .catch(function (error) {
                pending.className = 'ag-msg ag-msg--bot';
                if (error && error.fromServer) {
                    pending.textContent = error.message;
                    return;
                }
                pending.textContent = 'Désolé, l\'assistant est indisponible pour le moment. Réessayez dans un instant.';
            })
            .then(function () {
                setBusy(false);
                input.focus();
                list.scrollTop = list.scrollHeight;
            });
    }

    form.addEventListener('submit', function (e) {
        e.preventDefault();
        var text = input.value;
        input.value = '';
        send(text);
    });

    Array.prototype.forEach.call(root.querySelectorAll('[data-question]'), function (btn) {
        btn.addEventListener('click', function () {
            send(btn.getAttribute('data-question'));
        });
    });
})();
