package fr.cytech.jeegroupj;

import java.io.*;

import fr.cytech.jeegroupj.model.TestModel;
import fr.cytech.jeegroupj.service.TestModelService;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;


@WebServlet(name = "helloServlet", value = "/hello-servlet")
public class HelloServlet extends HttpServlet {
    private String message;
    private TestModelService testModelService;

    public void init() {
        message = "Hello World!";
        testModelService = new TestModelService();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html");

        if (testModelService.getAllTestModels().isEmpty()) {
            testModelService.createTestModel("Mathis", 20);
        }

        // Hello
        PrintWriter out = response.getWriter();
        out.println("<html><body>");
        out.println("<h1>" + message + "</h1>");
        out.println("<ul>");
        for (TestModel model: testModelService.getAllTestModels()) {
            out.println("<li>" + model.getName() + " " + model.getAge() + " ans</li>");
        }
        out.println("</ul>");
        out.println("</body></html>");
    }
}