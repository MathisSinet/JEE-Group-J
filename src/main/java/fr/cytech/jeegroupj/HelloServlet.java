package fr.cytech.jeegroupj;

import java.io.*;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


@WebServlet(name = "helloServlet", value = "/hello-servlet")
public class HelloServlet extends HttpServlet {
    private String message;

    public void init() {
        message = "Hello World!";
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");

        // Hello
        PrintWriter out = response.getWriter();
        out.println("<html><body>");
        out.println("<h1>" + message + "</h1>");
        out.println("</body></html>");

        String url = "jdbc:mysql://localhost:3306/demo_jakarta";

        try (Connection connection = DriverManager.getConnection(
                url, "jee_j_app", "haddache")) {
            System.out.println("Connexion MySQL OK");
        }
        catch (SQLException e) {
            System.out.println("MySQL Error");
            e.printStackTrace(System.out);
        }
    }

    public void destroy() {
    }
}