package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.service.AssistantService;
import fr.cytech.jeegroupj.service.UserService;
import fr.cytech.jeegroupj.util.Json;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Serves the assistant page and handles authenticated chat messages. */
@WebServlet(name = "clientAssistantServlet", urlPatterns = {
    "/client/assistant",
    "/client/assistant/message"
})
public class ClientAssistantServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/assistant.jsp";
    private static final int MAX_REQUEST_BYTES = 4_096;
    private static final int MAX_MESSAGE_CHARS = 1_000;
    private static final int MAX_HISTORY_LINES = 12;
    private static final String HISTORY_KEY = "assistantHistory";
    private static final String HISTORY_USER_KEY = "assistantHistoryUserId";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setContentType("application/json");
        resp.setHeader("Cache-Control", "no-store");

        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("application/json")) {
            writeError(resp, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                "Le message doit être envoyé au format JSON.");
            return;
        }

        if (req.getContentLengthLong() > MAX_REQUEST_BYTES) {
            writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                "Le message est trop volumineux.");
            return;
        }

        byte[] body = req.getInputStream().readNBytes(MAX_REQUEST_BYTES + 1);
        if (body.length > MAX_REQUEST_BYTES) {
            writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                "Le message est trop volumineux.");
            return;
        }

        final String message;
        try {
            Object payload = Json.parse(new String(body, StandardCharsets.UTF_8));
            Object messageNode = payload instanceof Map<?, ?> map ? map.get("message") : null;
            if (!(messageNode instanceof String messageText)) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Le message est manquant ou invalide.");
                return;
            }
            message = messageText.trim();
        }
        catch (IllegalArgumentException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Le format JSON est invalide.");
            return;
        }

        if (message.isBlank() || message.length() > MAX_MESSAGE_CHARS) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                "Le message doit contenir entre 1 et " + MAX_MESSAGE_CHARS + " caractères.");
            return;
        }

        User user = UserService.getCurrentUser(req);
        HttpSession session = req.getSession(false);
        if (user == null || session == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                "Reconnecte-toi pour utiliser l’assistant.");
            return;
        }

        final String answer;
        try {
            synchronized (session) {
                Long historyUserId = (Long) session.getAttribute(HISTORY_USER_KEY);
                if (!user.getId().equals(historyUserId)) {
                    session.removeAttribute(HISTORY_KEY);
                    session.setAttribute(HISTORY_USER_KEY, user.getId());
                }

                @SuppressWarnings("unchecked")
                List<String> history = (List<String>) session.getAttribute(HISTORY_KEY);
                if (history == null) {
                    history = new ArrayList<>();
                }

                answer = AssistantService.answer(user.getId(), message, history);
                history.add("Client : " + message);
                history.add("Assistant : " + answer);
                while (history.size() > MAX_HISTORY_LINES) {
                    history.remove(0);
                }
                session.setAttribute(HISTORY_KEY, history);
            }
        }
        catch (AssistantService.ConfigurationException e) {
            getServletContext().log("Assistant configuration is incomplete.");
            writeError(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                "L’assistant n’est pas configuré. Vérifie les variables API dans la configuration Tomcat.");
            return;
        }
        catch (AssistantService.AssistantApiException e) {
            getServletContext().log("Assistant provider returned HTTP " + e.getStatusCode() + ": " + e.getMessage());
            writeError(resp, HttpServletResponse.SC_BAD_GATEWAY,
                "OpenRouter a refusé la requête (HTTP " + e.getStatusCode() + ") : " + e.getMessage());
            return;
        }
        catch (Exception e) {
            getServletContext().log("Assistant request failed.", e);
            writeError(resp, HttpServletResponse.SC_BAD_GATEWAY,
                "L’assistant est momentanément indisponible. Réessaie dans un instant.");
            return;
        }

        resp.getWriter().write(Json.stringify(Map.of("reponse", answer)));
    }

    private static void writeError(HttpServletResponse resp, int status, String message)
            throws IOException {
        resp.setStatus(status);
        resp.getWriter().write(Json.stringify(Map.of("erreur", message)));
    }
}
