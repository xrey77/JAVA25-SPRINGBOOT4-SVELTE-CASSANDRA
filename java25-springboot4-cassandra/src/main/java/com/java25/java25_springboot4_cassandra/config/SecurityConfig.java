package com.java25.java25_springboot4_cassandra.config;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsPasswordService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.java25.java25_springboot4_cassandra.services.JwtUserDetailsService;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cassandra.repository.config.EnableReactiveCassandraRepositories;

import java.util.List;

import javax.crypto.SecretKey;

@Configuration
@EnableReactiveCassandraRepositories
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String secretKey;

    @Bean
    public ReactiveUserDetailsPasswordService userDetailsPasswordService(JwtUserDetailsService myService) {
        return (user, newPassword) -> myService.updatePassword(user, newPassword);
    }    

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
            .cors(Customizer.withDefaults())        		
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers(
                   "/v3/api-docs/**",      // Required for Swagger UI to fetch config/definition
                   "/swagger-ui/**",       // Swagger UI assets
                   "/swagger-ui.html",     // Legacy entry point
                   "/webjars/**"           // Swagger UI webjar dependencies
                   ).permitAll()            		
            	.pathMatchers("/auth/**", "/take/**", "/_app/**", "/static/**", "/images/**", "/users/**", "/products/**").permitAll()
                .pathMatchers("/", "/*.html", "/about", "/contact", "/profile").permitAll()
                .anyExchange().authenticated()
            )            
	        .oauth2ResourceServer(oauth2 -> oauth2
	        .jwt(jwt -> jwt.jwtDecoder(jwtDecoder()))
	        		)
	        		.build();
        
//        .httpBasic(httpBasic -> {})
//        .formLogin(formLogin -> {})
//        .build();
        
    }    
            
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();        
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() { // 6. Use ReactiveJwtDecoder
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        SecretKey spec = Keys.hmacShaKeyFor(keyBytes);
        return NimbusReactiveJwtDecoder.withSecretKey(spec).build();
    }
    
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }    
}
