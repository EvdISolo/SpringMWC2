package org.example.Application;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.example.сonfig.AppConfig;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;

public class Application {
    public static void main(String[] args) throws LifecycleException {
        // Создаем Tomcat
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);

        // Создаем контекст
        Context ctx = tomcat.addContext("", new File(".").getAbsolutePath());

        // Создаем Spring контекст
        AnnotationConfigWebApplicationContext appCtx = new AnnotationConfigWebApplicationContext();

        // ПРАВИЛЬНЫЙ СПОСОБ - указываем класс конфигурации
        appCtx.register(AppConfig.class); // Просто AppConfig.class, без полного пути

        appCtx.setServletContext(ctx.getServletContext());
        appCtx.refresh();

        // Создаем DispatcherServlet
        DispatcherServlet dispatcherServlet = new DispatcherServlet(appCtx);
        Wrapper servlet = Tomcat.addServlet(ctx, "dispatcher", dispatcherServlet);
        servlet.setLoadOnStartup(1);
        servlet.addMapping("/");

        // Запускаем
        tomcat.start();
        System.out.println("Server started on http://localhost:8080");
        tomcat.getServer().await();
    }
}