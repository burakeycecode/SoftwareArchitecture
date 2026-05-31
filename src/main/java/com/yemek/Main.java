package com.yemek;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.DefaultServlet;

public class Main {
    public static void main(String[] args) throws Exception {
        Server server = new Server(8080);
        
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        context.setResourceBase(".");
        
        context.addServlet(DefaultServlet.class, "/").setInitParameter("dirAllowed", "true");
        context.addServlet(MenuServlet.class, "/api/menu");
        context.addServlet(RestaurantServlet.class, "/api/restaurants");
        context.addServlet(OrderServlet.class, "/api/order");
        context.addServlet(GetOrdersServlet.class, "/api/orders");
        context.addServlet(DeliverOrderServlet.class, "/api/order/deliver");
        
        server.setHandler(context);
        server.start();
        System.out.println("Server started at http://localhost:8080");
        server.join();
    }
}