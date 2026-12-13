package com.scorecalculator.db;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DatabaseInitListener implements ServletContextListener {

  @Override
  public void contextInitialized(ServletContextEvent sce) {
    ServletContext ctx = sce.getServletContext();
    Database.init(
        ctx.getInitParameter("dbURL"),
        ctx.getInitParameter("dbUser"),
        ctx.getInitParameter("dbPassword"));
  }
}
