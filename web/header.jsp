<%-- 
    Document   : header.jsp
    Created on : Dec 5, 2026, 7:12:16 PM
    Author     : Nitro V15
--%>

<%@page import="controllers.LoginServlet"%>
<%
    LoginServlet.preventBackCache(response);
%>
<header class="header">
    <a href="index.jsp" class="brand-logo" aria-label="AAC Furniture Home">
        <img src="<%= request.getContextPath() %>/assets/images/logo.png" alt="AAC Furniture" class="brand-logo-image">
    </a>
    <div class="left bar">
        <div class="navigation">
            <div class="pages">
                <a href="index.jsp" class="nav-link">HOME</a>
                <a href="products" class="nav-link">PRODUCTS</a>
            </div>
            <form class="search" action="<%= request.getContextPath() %>/products" method="get" role="search">
                <button class="search-submit" type="submit" aria-label="Search products">
                    <img src="<%= request.getContextPath() %>/assets/images/search.png" alt="" class="search-icon">
                </button>
                <input type="search" name="q" value="<%= request.getAttribute("searchQuery") == null ? "" : request.getAttribute("searchQuery") %>" placeholder="What are you looking for?" aria-label="Search products">
            </form>
        </div>
        <p>${applicationScope.members}</p>
    </div>
    <div class="profile">
        <div class="profile-bar">
            <a href="cart"><img src="<%= request.getContextPath() %>/assets/images/cart.png" alt="Cart" class="profile-image"></a>
            <div class="signin-group">
                <div class="signin">
                    <img src="<%= request.getContextPath() %>/assets/images/profile.png" alt="Profile" class="profile-image">
                    <% if (LoginServlet.isLoggedIn(session)) { %>
                        <a href="signout.jsp"><%= String.valueOf(session.getAttribute("user")) %> (SIGN OUT)</a>
                    <% } else { %>
                        <a href="signin.jsp">SIGN IN</a>
                    <% } %>
                </div>
                <p>${applicationScope.course}</p>
            </div>
        </div>
    </div>
</header>
