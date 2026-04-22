package com.pharmacie.security;

import com.pharmacie.repository.UtilisateurRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtre JWT : intercepte chaque requête HTTP pour vérifier le token.
 * Ce filtre s'exécute AVANT que la requête n'arrive au contrôleur.
 * 
 * Processus :
 * 1. Extraire le token du header "Authorization: Bearer {token}"
 * 2. Valider le token
 * 3. Charger l'utilisateur et l'authentifier dans Spring Security
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        try {
            // Étape 1 : Extraire le token du header Authorization
            String jwt = parseJwt(request);

            // Étape 2 : Valider le token s'il est présent
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String email = jwtUtils.getUsernameFromJwtToken(jwt);

                // Étape 3 : Charger les détails de l'utilisateur depuis la BDD
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // Étape 4 : Créer l'objet d'authentification et le mettre dans le contexte
                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request));

                // Spring Security sait maintenant que l'utilisateur est authentifié
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            System.err.println("Impossible d'authentifier l'utilisateur : " + e.getMessage());
        }

        // Continuer la chaîne de filtres (passer au prochain filtre ou au contrôleur)
        filterChain.doFilter(request, response);
    }

    /**
     * Extrait le token JWT depuis le header "Authorization: Bearer {token}".
     * Retourne null si le header est absent ou mal formé.
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            return headerAuth.substring(7); // Enlève "Bearer " (7 caractères)
        }
        return null;
    }
}

// ---- Service qui charge l'utilisateur depuis la BDD pour Spring Security ----

/**
 * UserDetailsServiceImpl implémente l'interface Spring Security UserDetailsService.
 * Spring Security appelle loadUserByUsername() pour vérifier les credentials.
 */
@Component
@RequiredArgsConstructor
class UserDetailsServiceImpl implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Cherche l'utilisateur par email, lance une exception si introuvable
        com.pharmacie.entity.Utilisateur utilisateur = utilisateurRepository
            .findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Utilisateur non trouvé avec l'email : " + email));

        // Crée un UserDetails avec le rôle préfixé "ROLE_" (convention Spring Security)
        return new org.springframework.security.core.userdetails.User(
            utilisateur.getEmail(),
            utilisateur.getMotDePasse(),
            List.of(new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name()))
        );
    }
}
