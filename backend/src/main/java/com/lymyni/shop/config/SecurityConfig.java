package com.lymyni.shop.config;

import com.lymyni.shop.security.RestAccessDeniedHandler;
import com.lymyni.shop.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/*
 * Spring Security (spec §16): the backend decides who can do what.
 * Hiding a button in React is not enough; every request is checked here.
 *
 * Login: HTTP Basic (username + password sent with each request, over the Authorization header).
 * Stateless: no server session, so no session cookie and CSRF protection isn't needed.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           RestAuthenticationEntryPoint entryPoint,
                                           RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(basic -> basic.authenticationEntryPoint(entryPoint))
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(entryPoint)        // 401
                    .accessDeniedHandler(accessDeniedHandler))   // 403
            .authorizeHttpRequests(auth -> auth
                    // CORS pre-flight requests from the browser
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    // Swagger UI and the API description
                    .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/error").permitAll()
                    // Anyone can browse the shop
                    .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()
                    // ADMIN manages vendors and customers
                    .requestMatchers("/api/vendors", "/api/vendors/**").hasRole("ADMIN")
                    .requestMatchers("/api/customers", "/api/customers/**").hasRole("ADMIN")
                    // ADMIN and VENDOR manage products (a VENDOR only their own: checked in ProductService)
                    .requestMatchers(HttpMethod.POST, "/api/products").hasAnyRole("ADMIN", "VENDOR")
                    .requestMatchers(HttpMethod.PUT, "/api/products/**").hasAnyRole("ADMIN", "VENDOR")
                    .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasAnyRole("ADMIN", "VENDOR")
                    // Only a CUSTOMER can buy
                    .requestMatchers(HttpMethod.POST, "/api/orders").hasRole("CUSTOMER")
                    // Everything else (viewing orders, /api/auth/me): any logged-in user
                    .anyRequest().authenticated());
        return http.build();
    }

    // CORS (spec §23): only the React dev server may call the API from a browser. Not "*".
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Location"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    // Passwords are hashed with BCrypt, never stored as plain text
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
