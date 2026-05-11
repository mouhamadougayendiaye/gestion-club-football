//package com.example.gestionclubfootball.security.legacy.service;
//
//
//import com.example.gestionclubfootball.security.legacy.entity.Utilisateur;
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//public class JwtService {
//
//    private static final String SECRET_KEY = "gestion_club_football_secret_key_2026_spring_boot";
//    private static final long EXPIRATION = 86400000;
//
//    private SecretKey getSigningKey() {
//        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
//    }
//    // Génération du token
//    public String generateToken(Utilisateur utilisateur) {
//        Map<String, Object> claims = new HashMap<>();
//        claims.put("role", utilisateur.getRole().name());
//        return Jwts.builder()
//                .claims(claims) // Le rôle
//                .subject(utilisateur.getEmail()) // ajoute l'email
//                .issuedAt(new Date()) // La date de création
//                .expiration(new Date(System.currentTimeMillis() + EXPIRATION)) // date d'expiration
//                .signWith(getSigningKey()) // signe le token
//                .compact(); // génère le string finale
//    }
//
//    // Décodage du token
//    private Claims extractClaims(String token) {
//        return Jwts.parser()
//                .verifyWith(getSigningKey()) // vérifie la clé secrète
//                .build()
//                .parseSignedClaims(token) // décode le token
//                .getPayload(); // retourne les informations
//    }
//
//    // Extraction de l'email
//    public String extractEmail(String token) {
//        return extractClaims(token).getSubject();
//    }
//
//    // Extraction du rôle
//    public String extractRole(String token) {
//        return extractClaims(token).get("role", String.class);
//    }
//
//    // Vérification validité du token
//    public boolean isTokenValid(String token, Utilisateur utilisateur) {
//        return extractEmail(token).equals(utilisateur.getEmail()) && !isTokenExpired(token);
//    }
//
//    public boolean isTokenExpired(String token) {
//        return extractClaims(token).getExpiration().before(new Date());
//    }
//}