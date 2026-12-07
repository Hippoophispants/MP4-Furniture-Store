package controllers;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tracks unique visitors across landing pages using a HashSet in ServletContext.
 */
public class VisitorCounterServlet extends HttpServlet {

    public static final String VISITOR_COUNT_ATTR = "visitorCount";
    public static final String VISITOR_IDS_ATTR = "visitorIds";
    public static final String VISITOR_COOKIE = "visitorId";

    // Called at the top of landing pages so the cookie is sent before <jsp:include>
    public static String getOrCreateVisitorId(HttpServletRequest request, HttpServletResponse response) {
        String visitorId = (String) request.getAttribute(VISITOR_COOKIE);
        if (visitorId != null) {
            return visitorId;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (VISITOR_COOKIE.equals(c.getName()) && c.getValue() != null && !c.getValue().isEmpty()) {
                    visitorId = c.getValue();
                    break;
                }
            }
        }

        if (visitorId == null) {
            visitorId = UUID.randomUUID().toString();
            Cookie cookie = new Cookie(VISITOR_COOKIE, visitorId);
            cookie.setPath("/");
            response.addCookie(cookie);
        }

        request.setAttribute(VISITOR_COOKIE, visitorId);
        return visitorId;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletContext context = getServletContext();
        String visitorId = getOrCreateVisitorId(request, response);

        synchronized (context) {
            Set<String> visitorIds = (Set<String>) context.getAttribute(VISITOR_IDS_ATTR);
            if (visitorIds == null) {
                visitorIds = new HashSet<String>();
                context.setAttribute(VISITOR_IDS_ATTR, visitorIds);
            }
            visitorIds.add(visitorId);
            context.setAttribute(VISITOR_COUNT_ATTR, visitorIds.size());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
