<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="controllers.LoginServlet"%>
<%
    LoginServlet.preventBackCache(response);
    if (!LoginServlet.isLoggedIn(session)) {
        response.sendRedirect(LoginServlet.buildAppPath(request, "index.jsp"));
        return;
    }
    String currentUser = String.valueOf(session.getAttribute("user"));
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
        <title>Sign Out - AAC Furnitures</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />

        <main class="status-wrapper">
            <section class="status-card">
                <h1>SIGN OUT</h1>
                <p>
                    Are you sure you want to sign out of <strong><%= currentUser %></strong>?
                </p>
                <form action="<%= request.getContextPath() %>/logout" method="post">
                    <div class="status-actions">
                        <button type="submit" class="status-btn primary">Yes, Sign Out</button>
                        <a href="./index.jsp" class="status-btn">Cancel</a>
                    </div>
                </form>
            </section>
        </main>

        <jsp:include page="footer.jsp" />
    </body>
</html>
