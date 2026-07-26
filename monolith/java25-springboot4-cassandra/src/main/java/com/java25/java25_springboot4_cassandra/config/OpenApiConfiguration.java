package com.java25.java25_springboot4_cassandra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI supercarOpenAPI() {
        // Development Server
        Server devServer = new Server()
                .url("http://localhost:" + serverPort)
                .description("Local Development Server");
        
        // Production Server - Update with your actual production domain
        Server prodServer = new Server()
                .url("https://api.nike.com")
                .description("Production Server");

        Contact contact = new Contact()
                .email("rey107@gmail.com")
                .name("Reynald Marquez-Gragasin")
                .url("https://nike.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Nike Inc. API Management")
                .version("1.0")
                .contact(contact)
                .description("Reactive API for managing high-performance Nike Inc. data.")
                .license(mitLicense);

        // Security Scheme for JWT
        String securitySchemeName = "bearerAuth";
        SecurityScheme securityScheme = new SecurityScheme()
                .name(securitySchemeName)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components().addSecuritySchemes(securitySchemeName, securityScheme));
    }
}
