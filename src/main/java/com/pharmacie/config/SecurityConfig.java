package com.pharmacie.config;

import com.pharmacie.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuration de la sécurité Spring Security.
 * Définit quelles routes sont publiques et lesquelles nécessitent une authentification.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // Permet d'utiliser @PreAuthorize sur les méthodes
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    /**
     * Configure la chaîne de filtres de sécurité.
     * C'est le cœur de la configuration Spring Security.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Désactive CSRF : pas nécessaire avec JWT (stateless)
            .csrf(csrf -> csrf.disable())

            // Configure CORS (autorise les requêtes depuis le frontend)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Gestion des sessions : STATELESS = pas de session côté serveur (JWT gère l'état)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Définition des autorisations par route
            .authorizeHttpRequests(auth -> auth
                // Routes publiques (pas besoin de token)
                .requestMatchers("/api/auth/**").permitAll()

                // Route d'accueil pour tester que l'API fonctionne
                .requestMatchers("/api/health").permitAll()

                // Toutes les autres routes nécessitent un token valide
                .anyRequest().authenticated()
            );

        // Ajoute le filtre JWT avant le filtre d'authentification par défaut
        http.addFilterBefore(jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configure CORS pour autoriser le frontend (React/Vite) à appeler l'API.
     * Sans cette configuration, le navigateur bloquerait les requêtes cross-origin.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // URL de Vite
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * BCryptPasswordEncoder : hashe les mots de passe de manière sécurisée.
     * BCrypt est résistant aux attaques par force brute grâce au salt automatique.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager : composant Spring qui gère le processus de connexion.
     * Utilisé dans le contrôleur d'auth pour vérifier email/mot de passe.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /** Configure comment Spring Security charge et vérifie les utilisateurs */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}
