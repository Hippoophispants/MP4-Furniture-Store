package controllers;

import java.io.IOException;
import java.util.Date;
import java.util.HashSet;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext ctx = event.getServletContext();
        Date now = new Date();

        ctx.setAttribute("appDate", now);
        ctx.setAttribute("mpId", "MP4");
        ctx.setAttribute(VisitorCounterServlet.VISITOR_IDS_ATTR, new HashSet<String>());
        ctx.setAttribute(VisitorCounterServlet.VISITOR_COUNT_ATTR, 0);
        AccountStoreClass.init(ctx);
        try {
            ProductCatalogClass.load(ctx);
        } catch (IOException ex) {
            ctx.log("Unable to load product catalog at startup.", ex);
        }

        String members = "ABAD, Emmanuel James / ABELLA, Chris Mackenzie / COSTALES, Joven Augustus";
        ctx.setAttribute("members", members);
        
        String course = "ICS2608 / 2CSC";
        ctx.setAttribute("course", course);

        String footerInfo = "GROUP WEBAPP";
        ctx.setAttribute("footerInfo", footerInfo);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }
}