package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SessionService {
    /**
     * Returns the id of the currently connected user
     * @param request request
     * @return the id, or null if no user is connected
     */
    public static Long getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        return (Long) session.getAttribute("userId");
    }

    public static User getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        return new UserDAO().findById(getUserId(request));
    }

    public static void create(HttpServletRequest request, Long userId) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("userId", userId);
    }

    public static boolean exists(HttpServletRequest request) {
        return getUserId(request) != null;
    }

    public static void destroy(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }
}
