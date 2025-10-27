package com.robotech.config;

import com.robotech.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Permitir múltiples orígenes
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",  // Permitir localhost:3000
            "https://prueba1-vsoz--3000--1db57326.local-credentialless.webcontainer.io"  // URL adicional
        ));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));  // Permite todos los headers
        config.setAllowCredentials(true);  // Permite el envío de cookies o credenciales
        config.setExposedHeaders(Arrays.asList("Authorization"));  // Exponer el header Authorization

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 🔹 Health check público
                .requestMatchers("/api/health/**").permitAll()

                // 🔹 Swagger público
                .requestMatchers("/v3/api-docs/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui.html").permitAll()

                // 🔹 Endpoints de autenticación públicos
                .requestMatchers("/api/auth/**").permitAll()

                // 🔹 Endpoints de upload públicos
                .requestMatchers("/api/upload/**").permitAll()

                // 🔹 Nuevas rutas públicas
                .requestMatchers("/api/public/**").permitAll() 
                .requestMatchers("/api/open/**").permitAll() 

                // 🔹 Endpoints para admin
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/roles/**").hasRole("ADMIN")

                // 🔹 Endpoints para club owner
                .requestMatchers("/api/clubs/my-club").hasRole("CLUB_OWNER")
                .requestMatchers("/api/solicitudes/mi-club").hasRole("CLUB_OWNER")
                .requestMatchers("/api/solicitudes/{id}/aprobar").hasRole("CLUB_OWNER")
                .requestMatchers("/api/solicitudes/{id}/rechazar").hasRole("CLUB_OWNER")

                // 🔹 Endpoints para juez
                .requestMatchers("/api/competencias/enfrentamientos/**").hasRole("JUDGE")

                // 🔹 Endpoints para competidor
                .requestMatchers("/api/torneos/{id}/unirse").hasRole("COMPETITOR")

                // 🔹 Endpoints públicos de lectura
                .requestMatchers("/api/clubs").permitAll()
                .requestMatchers("/api/torneos/activos").permitAll()
                .requestMatchers("/api/competencias/torneo/**").permitAll()

                // 🔹 Endpoints de reportes
                .requestMatchers("/api/reportes/**").hasAnyRole("ADMIN", "CLUB_OWNER", "JUDGE")

                // 🔹 Resto de endpoints requieren autenticación
                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
