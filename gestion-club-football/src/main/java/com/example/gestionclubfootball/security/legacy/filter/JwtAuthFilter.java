//package com.example.gestionclubfootball.security.legacy.filter;
//
//import com.example.gestionclubfootball.security.legacy.entity.Utilisateur;
//import com.example.gestionclubfootball.security.legacy.repository.UtilisateurRepository;
//import com.example.gestionclubfootball.security.legacy.service.JwtService;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
//@Component
//@RequiredArgsConstructor
//public class JwtAuthFilter extends OncePerRequestFilter {
//
//    private final JwtService jwtService;
//    private final UtilisateurRepository utilisateurRepository;
//
//    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain)
//            throws ServletException, IOException {
//
//        // Récupère le header Authorization
//        String authHeader = request.getHeader("Authorization");
//
//        // Vérifie si le header est valide
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        // Extrait le token
//        String token = authHeader.substring(7);
//
//        // Extrait l'email du token
//        String email = jwtService.extractEmail(token);
//
//        // Vérifie si l'utilisateur n'est pas déjà authentifié
//        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//
//            // Cherche l'utilisateur en base
//            Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
//                    .orElse(null);
//
//            // Vérifie le token et autorise la requête
//            if (utilisateur != null && jwtService.isTokenValid(token, utilisateur)) {
//                UsernamePasswordAuthenticationToken authToken =
//                        new UsernamePasswordAuthenticationToken(
//                                utilisateur,
//                                null,
//                                utilisateur.getAuthorities()
//                        );
//                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                SecurityContextHolder.getContext().setAuthentication(authToken);
//            }
//        }
//
//        // Passe à la suite
//        filterChain.doFilter(request, response);
//    }
//}