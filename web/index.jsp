<%-- 
    Document   : index
    Created on : Dec 5, 2026, 6:14:35 PM
    Author     : Nitro V15
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" href="./styles/index.css">
        <link rel="stylesheet" href="./styles/header.css?">
        <link rel="stylesheet" href="./styles/footer.css">
        <title>Furniture Store</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />
        <jsp:include page="/visitor-counter" />
        <div class="visitor-counter" aria-label="Website visits">
            <span>WEBSITE VISITS:</span>
            <span class="visitor-count"><%= request.getAttribute("visitorCount") %></span>
        </div>
        <h1>Hello World!</h1>
        <jsp:include page="footer.jsp" />
    </body>
</html>
