<%-- 
    Document   : header.jsp
    Created on : Dec 5, 2026, 7:12:16 PM
    Author     : Nitro V15
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <link rel="stylesheet" href="./styles/header.css?v=5">
        <title>JSP Page</title>
    </head>
    <body>
        <header class="header">
            <div class="left bar">
                <div class="navigation">
                    <div class="pages">   
                        <a href="index.jsp" class="nav-link">HOME</a>   
                        <a href="products.jsp" class="nav-link">PRODUCTS</a>
                    </div>
                    <div class="search">
                        <img src="../web/assets/images/search.png" alt="Search" class="search-icon">
                        <input type="search" placeholder="What are you looking for?" aria-label="Search products">
                    </div>
                </div>
                <p>ABAD, Emmanuel James / ABELLA, Chris Mackenzie / COSTALES, Joven Augustus</p>
            </div>
            <div class="profile">
                <div class="profile-bar">
                    <a href="cart.jsp"><img src="../web/assets/images/cart.png" alt="Cart" class="profile-image"></a>
                    <div class="signin-group">
                        <div class="signin">
                            <img src="../web/assets/images/profile.png" alt="Profile" class="profile-image">
                            <a href="signin.jsp">SIGN IN</a>
                        </div>
                        <p>ICS2608 / 2CSC</p>
                    </div>
                </div>
            </div>
        </header>
    </body>
</html>
