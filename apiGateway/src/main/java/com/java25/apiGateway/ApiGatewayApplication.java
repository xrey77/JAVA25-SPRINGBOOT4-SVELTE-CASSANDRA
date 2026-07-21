package com.java25.apiGateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.simple.SimpleDiscoveryClientAutoConfiguration;

@SpringBootApplication(exclude = { SimpleDiscoveryClientAutoConfiguration.class })
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}


// package com.java25.apiGateway;

// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication
// public class ApiGatewayApplication {

// 	public static void main(String[] args) {
// 		SpringApplication.run(ApiGatewayApplication.class, args);
// 	}

// }
