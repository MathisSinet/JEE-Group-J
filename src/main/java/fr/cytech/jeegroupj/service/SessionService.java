package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Session service
 */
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

    /**
     * Returns the currently connected user.
     * @param request HTTP request
     * @return the user, or null if no user is connected
     */
    public static User getUser(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return null;
        }
        return new UserDAO().findById(userId);
    }

    /**
     * Creates a session
     * @param request request
     * @param user user
     */
    public static void create(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userFirstName", user.getFirstname());
        session.setAttribute("userLastName", user.getLastname());
        session.setAttribute("userRole", user.getUserType());
    }

    /**
     * Checks if the session exists
     * @param request request
     * @return true if the session exists
     */
    public static boolean exists(HttpServletRequest request) {
        return getUserId(request) != null;
    }

    /**
     * Destroys the current session
     * @param request request
     */
    public static void destroy(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }
}
