package controllers;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class ErrorTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String codeParameter = request.getParameter("code");
        int code;
        try {
            code = Integer.parseInt(codeParameter);
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if (code == HttpServletResponse.SC_INTERNAL_SERVER_ERROR) {
            throw new RuntimeException("Test exception for the custom error page.");
        }
        if (code == HttpServletResponse.SC_BAD_REQUEST
                || code == HttpServletResponse.SC_FORBIDDEN
                || code == HttpServletResponse.SC_NOT_FOUND) {
            response.sendError(code);
            return;
        }

        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }
}
