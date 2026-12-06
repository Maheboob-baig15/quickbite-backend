package com.quickbite.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.quickbite.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/**").permitAll()
            	    .requestMatchers(HttpMethod.POST, "/api/ai/recommend").permitAll()
            	    .requestMatchers("/ws/**").permitAll()
            	    .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
            	    .requestMatchers(HttpMethod.GET, "/api/restaurants/my").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.GET, "/api/restaurants", "/api/restaurants/{id}", "/api/restaurants/search").permitAll()
            	    .requestMatchers(HttpMethod.GET, "/api/foods/**").permitAll()

            	    // Partner & Admin only routes
            	   
            	    .requestMatchers(HttpMethod.POST, "/api/restaurants/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/restaurants/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.DELETE, "/api/restaurants/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PATCH, "/api/restaurants/*/approve").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.POST, "/api/foods/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/foods/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PATCH, "/api/foods/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.DELETE, "/api/foods/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.GET, "/api/orders").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/orders/*/status").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.PUT, "/api/orders/*/location").hasAnyRole("RESTAURANT_OWNER", "ADMIN")
            	    .requestMatchers(HttpMethod.GET, "/api/analytics/**").hasAnyRole("RESTAURANT_OWNER", "ADMIN")

            	 // Promo Coupons
            	    .requestMatchers(HttpMethod.GET, "/api/coupons/active").permitAll()
            	    .requestMatchers(HttpMethod.GET, "/api/reviews/restaurant/**").permitAll()
            	    .requestMatchers(HttpMethod.POST, "/api/coupons/validate").authenticated()
            	    .requestMatchers(HttpMethod.GET, "/api/coupons").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.POST, "/api/coupons").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.PATCH, "/api/coupons/**").hasRole("ADMIN")
            	    .requestMatchers(HttpMethod.DELETE, "/api/coupons/**").hasRole("ADMIN")
            	    
            	    .anyRequest().authenticated()
            	)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}