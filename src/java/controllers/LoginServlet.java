package controllers;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Handles user authentication and guest-to-customer login redirects.
 * Unauthenticated visitors default to the "guest" role.
 */
public class LoginServlet extends HttpServlet {

    public static final String ROLE_GUEST = "guest";
    public static final String ROLE_CUSTOMER = "customer";

    private final Map<String, String> customerAccounts = new HashMap<String, String>();
    private String loginPage;
    private String homePage;
    private String errorPage;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        customerAccounts.clear();
        String accountsParam = getInitOrDefault(
                config,
                "customerAccounts",
                "customer:customer123,emmanuel:emmanuel123,chris:chris123,joven:joven123"
        );
        parseAccounts(accountsParam);

        loginPage = getInitOrDefault(config, "loginPage", "signin.jsp");
        homePage = getInitOrDefault(config, "homePage", "index.jsp");
        errorPage = getInitOrDefault(config, "errorPage", "error.jsp");
    }

    private void parseAccounts(String accountsParam) {
        String[] entries = accountsParam.split(",");
        for (String entry : entries) {
            String trimmed = entry.trim();
            int separator = trimmed.indexOf(':');
            if (separator > 0 && separator < trimmed.length() - 1) {
                String username = trimmed.substring(0, separator).trim();
                String password = trimmed.substring(separator + 1);
                if (!username.isEmpty() && !password.isEmpty()) {
                    customerAccounts.put(username, password);
                }
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        preventBackCache(response);

        String redirect = sanitizeRedirect(request.getParameter("redirect"));
        if (redirect != null) {
            request.getSession(true).setAttribute("redirectAfterLogin", redirect);
        }

        if (isLoggedIn(request.getSession(false))) {
            response.sendRedirect(buildAppPath(request, homePage));
            return;
        }

        request.getRequestDispatcher("/" + loginPage).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        preventBackCache(response);

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            request.setAttribute("error", "Please enter both username and password.");
            request.getRequestDispatcher("/" + errorPage).forward(request, response);
            return;
        }

        username = username.trim();
        String expectedPassword = customerAccounts.get(username);
        if (expectedPassword == null || !expectedPassword.equals(password)) {
            request.setAttribute("error", "Invalid username or password.");
            request.getRequestDispatcher("/" + errorPage).forward(request, response);
            return;
        }

        HttpSession oldSession = request.getSession(false);
        String target = null;
        CartServlet guestCart = null;
        Boolean visitCounted = null;
        if (oldSession != null) {
            target = sanitizeRedirect((String) oldSession.getAttribute("redirectAfterLogin"));
            Object oldCart = oldSession.getAttribute("shoppingCart");
            if (oldCart instanceof CartServlet) {
                guestCart = (CartServlet) oldCart;
            }
            visitCounted = (Boolean) oldSession.getAttribute(VisitorCounterServlet.SESSION_COUNTED_ATTR);
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", username);
        session.setAttribute("role", ROLE_CUSTOMER);

        // Load this account's saved cart and merge any items added before signing in
        CartServlet accountCart = AccountStore.loadCart(getServletContext(), username);
        if (guestCart != null && !guestCart.getQuantities().isEmpty()) {
            for (Map.Entry<String, Integer> entry : guestCart.getQuantities().entrySet()) {
                accountCart.addProduct(entry.getKey(), entry.getValue());
            }
            AccountStore.saveCart(getServletContext(), username, accountCart);
        }
        session.setAttribute("shoppingCart", accountCart);

        // Load this account's saved checkout personal details
        Map<String, String> savedDetails = AccountStore.loadBuyerDetails(getServletContext(), username);
        session.setAttribute("buyerDetails", savedDetails);

        if (Boolean.TRUE.equals(visitCounted)) {
            session.setAttribute(VisitorCounterServlet.SESSION_COUNTED_ATTR, Boolean.TRUE);
        }

        if (target != null) {
            response.sendRedirect(buildAppPath(request, target));
        } else {
            response.sendRedirect(buildAppPath(request, homePage));
        }
    }

    /**
     * Returns the current session role, defaulting to "guest" when not logged in.
     */
    public static String getUserRole(HttpSession session) {
        if (session == null) {
            return ROLE_GUEST;
        }
        Object role = session.getAttribute("role");
        if (role == null || role.toString().trim().isEmpty()) {
            return ROLE_GUEST;
        }
        return role.toString();
    }

    /**
     * Returns true only if the session belongs to a signed-in user (not guest).
     */
    public static boolean isLoggedIn(HttpSession session) {
        return session != null
                && session.getAttribute("user") != null
                && !ROLE_GUEST.equalsIgnoreCase(getUserRole(session));
    }

    /**
     * Enforces login before purchase/checkout. Guests are redirected to the login
     * page and returned to {@code returnTo} once signed in.
     */
    public static boolean requireLogin(HttpServletRequest request, HttpServletResponse response,
            String returnTo) throws IOException {
        HttpSession session = request.getSession(false);
        if (isLoggedIn(session)) {
            return true;
        }

        HttpSession guestSession = request.getSession(true);
        String safeReturn = sanitizeRedirect(returnTo);
        if (safeReturn != null) {
            guestSession.setAttribute("redirectAfterLogin", safeReturn);
        }
        guestSession.setAttribute("loginNotice", "Please sign in to complete your purchase.");
        preventBackCache(response);
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }

    /**
     * Prevents browsers from serving cached authenticated pages via Back/Forward.
     */
    public static void preventBackCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    private static String getInitOrDefault(ServletConfig config, String name, String fallback) {
        String value = config.getInitParameter(name);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    private static String sanitizeRedirect(String path) {
        if (path == null) {
            return null;
        }
        String trimmed = path.trim();
        if (trimmed.isEmpty()
                || trimmed.startsWith("http://")
                || trimmed.startsWith("https://")
                || trimmed.startsWith("//")
                || trimmed.contains("\r")
                || trimmed.contains("\n")) {
            return null;
        }
        return trimmed;
    }

    public static String buildAppPath(HttpServletRequest request, String path) {
        String ctx = request.getContextPath();
        if (path.startsWith(ctx + "/") || path.equals(ctx)) {
            return path;
        }
        if (path.startsWith("/")) {
            return ctx + path;
        }
        return ctx + "/" + path;
    }
}
