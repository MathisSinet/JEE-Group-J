package fr.cytech.jeegroupj.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Serves the assistant page while the assistant backend is being developed. */
@WebServlet(name = "clientAssistantServlet", urlPatterns = "/client/assistant")
public class ClientAssistantServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/assistant.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
