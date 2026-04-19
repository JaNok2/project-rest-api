package com.project.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
// config for serving avatar files as static resources
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.avatars-dir}") private String avatarsDir;

    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Paths.get(avatarsDir).toAbsolutePath().normalize();
        String loc = dir.toUri().toString();
        if (!loc.endsWith("/")) loc += "/";
        registry.addResourceHandler("/static/avatars/**")
                .addResourceLocations(loc)
                .setCachePeriod(3600)
                .resourceChain(true);
        System.out.println("[AVATARS] Serving from: " + loc + " for /static/avatars/**");
        System.out.println("[AVATARS] user.dir = " + System.getProperty("user.dir"));
    }
}

