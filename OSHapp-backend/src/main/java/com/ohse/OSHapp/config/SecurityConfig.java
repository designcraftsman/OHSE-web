package com.ohse.OSHapp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthConverter jwtAuthConverter;

    @Bean
    public SecurityFilterChain api(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/health").permitAll()
                .requestMatchers("/test-email").permitAll()
                .requestMatchers("/api/v1/account/forgot-password").permitAll()
                .requestMatchers("/api/v1/account/reset-password").permitAll()
                .requestMatchers("/api/notifications").permitAll()
                .requestMatchers("/api/notifications/unread-count").permitAll()
                .requestMatchers("/api/notifications/simulate-rendezvous").permitAll()
                .requestMatchers("/api/notifications/*/read").permitAll()
                .requestMatchers("/api/notifications/*").permitAll()
                .requestMatchers("/api/notifications/cleanup-test").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/rh/**").hasRole("RESP_RH")
                .requestMatchers("/infirmier/**").hasRole("INFIRMIER_ST")
                .requestMatchers("/medecin/**").hasRole("MEDECIN_TRAVAIL")
                .requestMatchers("/hse/**").hasRole("RESP_HSE")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(o2 -> o2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter))
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:3001", "http://localhost:3002"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With", "Cache-Control", "X-File-Name"));
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Location"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
