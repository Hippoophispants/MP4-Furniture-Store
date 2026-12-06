package controllers;

import java.io.IOException;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Tracks total visitor sessions across application landing pages using
 * ServletContext and HttpSession to avoid double-counting within a session.
 */
public class VisitorCounterServlet extends HttpServlet {

    public static final String VISITOR_COUNT_ATTR = "visitorCount";
    public static final String SESSION_COUNTED_ATTR = "visitCounted";

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletContext context = getServletContext();
        HttpSession session = request.getSession(true);
        Integer visitorCount;

        synchronized (context) {
            visitorCount = (Integer) context.getAttribute(VISITOR_COUNT_ATTR);
            if (visitorCount == null) {
                visitorCount = 0;
            }
            if (!Boolean.TRUE.equals(session.getAttribute(SESSION_COUNTED_ATTR))) {
                visitorCount++;
                context.setAttribute(VISITOR_COUNT_ATTR, visitorCount);
                session.setAttribute(SESSION_COUNTED_ATTR, Boolean.TRUE);
            }
        }
        request.setAttribute(VISITOR_COUNT_ATTR, visitorCount);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Tracks and exposes total application visitor count.";
    }
}
