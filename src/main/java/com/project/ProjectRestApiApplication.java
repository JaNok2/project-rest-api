package com.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class ProjectRestApiApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ProjectRestApiApplication.class);
        app.setWebApplicationType(WebApplicationType.SERVLET); // на всякий случай
        app.run(args);
    }
}
