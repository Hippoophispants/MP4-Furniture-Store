<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="controllers.LoginServlet"%>
<%
    LoginServlet.preventBackCache(response);
    String errorMessage = (String) request.getAttribute("error");
    if (errorMessage == null || errorMessage.trim().isEmpty()) {
        errorMessage = "Authentication failed. Please check your username and password and try again.";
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
        <title>Sign In Error - AAC Furnitures</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />

        <main class="status-wrapper">
            <section class="status-card">
                <h1>SIGN IN FAILED</h1>
                <p><%= errorMessage %></p>
                <div class="status-actions">
                    <a href="<%= request.getContextPath() %>/login" class="status-btn primary">Try Again</a>
                    <a href="./index.jsp" class="status-btn">Continue as Guest</a>
                </div>
            </section>
        </main>

        <jsp:include page="footer.jsp" />
    </body>
</html>
