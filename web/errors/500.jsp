<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<%!
    private String escapeErrorHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    response.setStatus(500);
    Object errorStatus = request.getAttribute("javax.servlet.error.status_code");
    int statusCode = 500;
    if (errorStatus instanceof Number) {
        statusCode = ((Number) errorStatus).intValue();
    }
    String requestUri = (String) request.getAttribute("javax.servlet.error.request_uri");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/base.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/auth.css">
        <title>Internal Server Error - AAC Furnitures</title>
    </head>
    <body>
        <jsp:include page="../header.jsp" />

        <main class="status-wrapper">
            <section class="status-card">
                <h1>INTERNAL SERVER ERROR</h1>
                <p>HTTP <%= statusCode %></p>
                <p>Something went wrong on our end. Please try again later.</p>
                <% if (requestUri != null && !requestUri.trim().isEmpty()) { %>
                    <p>Requested: <%= escapeErrorHtml(requestUri) %></p>
                <% } %>
                <div class="status-actions">
                    <a href="${pageContext.request.contextPath}/index.jsp" class="status-btn primary">Back to Home</a>
                    <a href="${pageContext.request.contextPath}/products" class="status-btn">Go to Products</a>
                </div>
            </section>
        </main>

        <jsp:include page="../footer.jsp" />
    </body>
</html>
