package com.dorara.application.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.dorara.application.security.JwtFilter;

import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final JwtFilter jwtFilter;

	public SecurityConfig(JwtFilter jwtFilter) {
	    this.jwtFilter = jwtFilter;
	}

    // ✅ Authentication Manager (needed for login)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ✅ Main Security Config
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    	System.out.println("=== SECURITY CONFIG LOADED ===");

    	http
    	.cors(cors -> {})
        .csrf(csrf -> csrf.disable())

        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )

        .authorizeHttpRequests(auth -> auth

        	    // ✅ Swagger
        	    .requestMatchers(
        	        "/swagger-ui/**",
        	        "/v3/api-docs/**",
        	        "/swagger-ui.html",
        	        "/uploads/**"
        	    ).permitAll()

        	    // ✅ Public auth
        	    .requestMatchers("/api/auth/**").permitAll()

        	    // 🔒 ADMIN-only FIRST (important!)
        	    .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
        	    .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
        	    .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")

        	    // ✅ THEN allow GET (public)
        	    .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
        	    .requestMatchers("/api/orders/**").authenticated()
        	    
        	 // User endpoints
        	    .requestMatchers("/api/orders/my").authenticated()

        	    // Admin endpoints
        	    .requestMatchers("/api/orders/admin").hasRole("ADMIN")
        	    .requestMatchers("/api/orders/*/status").hasRole("ADMIN")
        	    
        	    .requestMatchers("/api/cart/**").authenticated()
        	    .requestMatchers("/api/orders/checkout").authenticated()

        	    // everything else
        	    .anyRequest().authenticated()
        	)

        // 🔥 ADD THIS LINE
        .exceptionHandling(ex -> ex
            .authenticationEntryPoint((request, response, authException) -> {
                System.out.println("=== UNAUTHORIZED REQUEST ===");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            })
        )

        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}