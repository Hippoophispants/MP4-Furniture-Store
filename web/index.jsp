<%-- 
    Document   : index
    Created on : Dec 5, 2026, 6:14:35 PM
    Author     : Nitro V15
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="controllers.LoginServlet"%>
<%@page import="controllers.VisitorCounterServlet"%>
<%
    LoginServlet.preventBackCache(response);
    VisitorCounterServlet.getOrCreateVisitorId(request, response);
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" href="./styles/base.css">
        <link rel="stylesheet" href="./styles/header.css">
        <link rel="stylesheet" href="./styles/footer.css">
        <link rel="stylesheet" href="./styles/index.css">
        <title>Furniture Store</title>
    </head>
    <body>
        <jsp:include page="header.jsp" />
        <jsp:include page="/visitor-counter" />
        <div class="visitor-counter" aria-label="Website visitors">
            <span>WEBSITE VISITORS:</span>
            <span class="visitor-count">${applicationScope.visitorCount}</span>
        </div>

        <!-- Welcome Section -->
        <article class="welcome grid-container">
            <div class="welcome-message">
                <h1>FURNITURE, THOUGHTFULLY MADE.</h1>  
                <p>Welcome to AAC Furnitures. Browse beds, tables, sofas, and storage online, add your favorites to the cart, and have them delivered to your door. Simple, durable pieces designed for the way you actually live.</p>
                <a href="./products" class="cta-button">Browse Products <img src="<%= request.getContextPath() %>/assets/images/redirect.png" alt="redirect icon"></a>
            </div>
            <div class="images">
                <img src="<%= request.getContextPath() %>/assets/images/tables/lumi-nesting-tables.jpg" alt="Lumi nesting tables" class="image">
                <img src="<%= request.getContextPath() %>/assets/images/cabinets&wardrobes/ester-sideboard.jpg" alt="Ester sideboard" class="image">
                <img src="<%= request.getContextPath() %>/assets/images/cabinets&wardrobes/lova-two-door-wardrobe.jpg" alt="Lova two-door wardrobe" class="image">
                <img src="<%= request.getContextPath() %>/assets/images/desks/isa-computer-desk.jpg" alt="Isa computer desk" class="image">
            </div>
        </article>

        <!-- Featured Section -->
        <article class="featured grid-container">
            <div class="featured-message">
                <h2>FEATURED</h2>
                <p>Discover our curated selection of furniture pieces that combine style, functionality, and quality craftsmanship. Each item is designed to enhance your living space and provide lasting comfort.</p>
            </div>
            <div class="featured-images">
                <div class="featured-card">
                    <a href="./product-details?id=sofas-lova-two-seater-sofa" class="featured-card-image-link" aria-label="View Lova Two-Seater Sofa details">
                        <img src="<%= request.getContextPath() %>/assets/images/sofas&sectionals/lova-two-seater-sofa.jpg" alt="Lova two-seater sofa in a bright living room" class="featured-card-image">
                    </a>
                    <div class="featured-card-details">
                        <h3><a href="./product-details?id=sofas-lova-two-seater-sofa">Lova Two-Seater Sofa</a></h3>
                        <a href="./product-details?id=sofas-lova-two-seater-sofa" class="featured-card-button">View Product <img src="<%= request.getContextPath() %>/assets/images/redirect.png" alt=""></a>
                    </div>
                </div>
                <div class="featured-card">
                    <a href="./product-details?id=beds-alvar-bed-frame" class="featured-card-image-link" aria-label="View Alvar Bed Frame details">
                        <img src="<%= request.getContextPath() %>/assets/images/beds/alvar-bed-frame.jpg" alt="Alvar bed frame in a modern bedroom" class="featured-card-image">
                    </a>
                    <div class="featured-card-details">
                        <h3><a href="./product-details?id=beds-alvar-bed-frame">Alvar Bed Frame</a></h3>
                        <a href="./product-details?id=beds-alvar-bed-frame" class="featured-card-button">View Product <img src="<%= request.getContextPath() %>/assets/images/redirect.png" alt=""></a>
                    </div>
                </div>
            </div>
        </article>

        <!-- Categories Section -->
        <article class="categories grid-container">
            <div class="categories-message">
                <h2>CATEGORIES</h2>
                <p>Explore our furniture categories to find pieces that suit every room and routine. From beds and mattresses to seating, tables, desks, and storage, discover furniture made for comfortable everyday living.</p>
            </div>
            <div class="category-grid">
                <a href="./products?q=Beds" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/beds/alvar-bed-frame.jpg" alt="Alvar bed frame in a modern bedroom">
                    <span>BEDS</span>
                </a>
                <a href="./products?q=Mattresses" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/mattresses/vika-foam-mattress.jpg" alt="Vika foam mattress">
                    <span>MATTRESSES</span>
                </a>
                <a href="./products?q=Sofas%20%26%20Sectionals" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/sofas&sectionals/finn-sectional-sofa.jpg" alt="Finn sectional sofa in a bright living room">
                    <span>SOFAS &amp; SECTIONALS</span>
                </a>
                <a href="./products?q=Chairs" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/chairs/tage-dining-chair.jpg" alt="Tage dining chairs around a table">
                    <span>CHAIRS</span>
                </a>
                <a href="./products?q=Tables" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/tables/alva-dining-table.jpg" alt="Alva dining table">
                    <span>TABLES</span>
                </a>
                <a href="./products?q=Desks" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/desks/nord-standing-desk.jpg" alt="Nord standing desk in a workspace">
                    <span>DESKS</span>
                </a>
                <a href="./products?q=Cabinets%20%26%20Wardrobes" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/cabinets&wardrobes/lova-two-door-wardrobe.jpg" alt="Lova two-door wardrobe">
                    <span>CABINETS &amp; WARDROBES</span>
                </a>
                <a href="./products?q=Shelves%20%26%20Bookcases" class="category-card">
                    <img src="<%= request.getContextPath() %>/assets/images/shelves/alva-wall-shelf.jpg" alt="Alva wall shelf">
                    <span>SHELVES &amp; BOOKCASES</span>
                </a>
            </div>
        </article>
        <jsp:include page="footer.jsp" />
    </body>
</html>
