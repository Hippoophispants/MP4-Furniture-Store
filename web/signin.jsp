<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="controllers.LoginServlet"%>
<%@page import="controllers.VisitorCounterServlet"%>
<%
    LoginServlet.preventBackCache(response);
    if (LoginServlet.isLoggedIn(session)) {
        response.sendRedirect(LoginServlet.buildAppPath(request, "index.jsp"));
        return;
    }
    VisitorCounterServlet.getOrCreateVisitorId(request, response);
    String loginNotice = (session != null) ? (String) session.getAttribute("loginNotice") : null;
    if (loginNotice != null) {
        session.removeAttribute("loginNotice");
    }
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" href="./styles/base.css">
        <link rel="stylesheet" href="./styles/header.css">
        <link rel="stylesheet" href="./styles/footer.css">
        <link rel="stylesheet" href="./styles/auth.css">
        <title>Sign In - AAC Furnitures</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />
        <jsp:include page="/visitor-counter" />
        <div class="visitor-counter" aria-label="Website visitors">
            <span>WEBSITE VISITORS:</span>
            <span class="visitor-count">${applicationScope.visitorCount}</span>
        </div>

        <main class="status-wrapper">
            <section class="status-card">
                <h1>SIGN IN</h1>
                <p>Sign in with your customer account to complete checkout and save your cart items and delivery details across sessions.</p>

                <% if (loginNotice != null && !loginNotice.trim().isEmpty()) { %>
                    <div class="auth-notice"><%= loginNotice %></div>
                <% } %>

                <form action="<%= request.getContextPath() %>/login" method="post" class="auth-form">
                    <div class="auth-field">
                        <label for="username">Username</label>
                        <input type="text" id="username" name="username" placeholder="Enter username" required>
                    </div>
                    <div class="auth-field">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" placeholder="Enter password" required>
                    </div>
                    <div class="status-actions">
                        <button type="submit" class="status-btn primary">Sign In</button>
                        <a href="./index.jsp" class="status-btn">Continue as Guest</a>
                    </div>
                </form>
            </section>
        </main>

        <jsp:include page="footer.jsp" />
    </body>
</html>
