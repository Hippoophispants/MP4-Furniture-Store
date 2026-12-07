package controllers;

import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Displays sign-out confirmation on GET and invalidates the session on POST.
 */
public class LogoutServlet extends HttpServlet {

    private String confirmPage;
    private String logoutRedirect;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        confirmPage = getInitOrDefault(config, "confirmPage", "signout.jsp");
        logoutRedirect = getInitOrDefault(config, "logoutRedirect", "index.jsp");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LoginServlet.preventBackCache(response);
        if (!LoginServlet.isLoggedIn(request.getSession(false))) {
            response.sendRedirect(LoginServlet.buildAppPath(request, logoutRedirect));
            return;
        }
        request.getRequestDispatcher("/" + confirmPage).forward(request, response);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (LoginServlet.isLoggedIn(session)) {
                String username = String.valueOf(session.getAttribute("user"));
                Object cartObj = session.getAttribute("shoppingCart");
                if (cartObj instanceof CartClass) {
                    AccountStoreClass.saveCart(getServletContext(), username, (CartClass) cartObj);
                }
                Object detailsObj = session.getAttribute("buyerDetails");
                if (detailsObj instanceof Map) {
                    AccountStoreClass.saveBuyerDetails(getServletContext(), username, (Map<String, String>) detailsObj);
                }
            }
            session.invalidate();
        }

        LoginServlet.preventBackCache(response);
        response.sendRedirect(LoginServlet.buildAppPath(request, logoutRedirect));
    }

    private static String getInitOrDefault(ServletConfig config, String name, String fallback) {
        String value = config.getInitParameter(name);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }
}
