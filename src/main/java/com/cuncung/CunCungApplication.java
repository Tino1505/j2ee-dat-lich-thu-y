package com.cuncung;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class CunCungApplication {

    public static void main(String[] args) {
        SpringApplication.run(CunCungApplication.class, args);
    }

    @EventListener(WebServerInitializedEvent.class)
    public void onWebServerReady(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        Environment env = event.getApplicationContext().getEnvironment();
        String contextPath = env.getProperty("server.servlet.context-path", "");
        String url = "http://localhost:" + port + contextPath;

        System.out.println();
        System.out.println("==================================================");
        System.out.println("  Cun Cung Web App is running!");
        System.out.println("  URL: " + url);
        System.out.println("==================================================");
        System.out.println();
    }
}