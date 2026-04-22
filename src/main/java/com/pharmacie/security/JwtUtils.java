package com.pharmacie.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Utilitaire JWT : génère et valide les tokens d'authentification.
 * Un token JWT (JSON Web Token) est une chaîne encodée contenant :
 * - Le nom d'utilisateur (subject)
 * - La date d'expiration
 * - Une signature pour vérifier l'authenticité
 */
@Component
public class JwtUtils {

    /** Clé secrète lue depuis application.properties */
    @Value("${jwt.secret}")
    private String jwtSecret;

    /** Durée de validité en ms (86400000 = 24h) */
    @Value("${jwt.expiration}")
    private int jwtExpirationMs;

    /**
     * Génère un token JWT à partir des informations d'authentification.
     * Appelé lors de la connexion réussie.
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        return Jwts.builder()
                .setSubject(userPrincipal.getUsername())           // Nom d'utilisateur (email)
                .setIssuedAt(new Date())                            // Date de création
                .setExpiration(new Date(new Date().getTime() + jwtExpirationMs)) // Date d'expiration
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Signature
                .compact();
    }

    /**
     * Extrait le nom d'utilisateur (email) depuis un token JWT.
     * Utilisé pour identifier l'utilisateur à chaque requête.
     */
    public String getUsernameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Vérifie si un token est valide (non expiré, signature correcte).
     * Retourne false si le token est invalide ou altéré.
     */
    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token invalide, expiré ou mal formé
            System.err.println("Token JWT invalide : " + e.getMessage());
            return false;
        }
    }

    /** Convertit la clé secrète en format utilisable pour signer les tokens */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }
}
