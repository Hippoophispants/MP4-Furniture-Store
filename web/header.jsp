<%-- 
    Document   : header.jsp
    Created on : Dec 5, 2026, 7:12:16 PM
    Author     : Nitro V15
--%>

<header class="header">
    <div class="left bar">
        <div class="navigation">
            <div class="pages">
                <a href="index.jsp" class="nav-link">HOME</a>
                <a href="products.jsp" class="nav-link">PRODUCTS</a>
            </div>
            <div class="search">
                <img src="<%= request.getContextPath() %>/assets/images/search.png" alt="Search" class="search-icon">
                <input type="search" placeholder="What are you looking for?" aria-label="Search products">
            </div>
        </div>
        <p>${applicationScope.members}</p>
    </div>
    <div class="profile">
        <div class="profile-bar">
            <a href="cart.jsp"><img src="<%= request.getContextPath() %>/assets/images/cart.png" alt="Cart" class="profile-image"></a>
            <div class="signin-group">
                <div class="signin">
                    <img src="<%= request.getContextPath() %>/assets/images/profile.png" alt="Profile" class="profile-image">
                    <a href="signin.jsp">SIGN IN</a>
                </div>
                <p>${applicationScope.course}</p>
            </div>
        </div>
    </div>
</header>
