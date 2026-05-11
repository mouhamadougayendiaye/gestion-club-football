//package com.example.gestionclubfootball.security.legacy.service;
//
//import com.example.gestionclubfootball.exception.BadRequestException;
//import com.example.gestionclubfootball.security.legacy.dto.AuthRequestDTO;
//import com.example.gestionclubfootball.security.legacy.dto.AuthResponseDTO;
//import com.example.gestionclubfootball.security.legacy.dto.RegisterRequestDTO;
//import com.example.gestionclubfootball.security.legacy.entity.Utilisateur;
//import com.example.gestionclubfootball.security.legacy.repository.UtilisateurRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//@Service
//@RequiredArgsConstructor
//public class AuthServiceImpl implements AuthService {
//    private final UtilisateurRepository utilisateurRepository;
//    private final JwtService jwtService;
//    private final PasswordEncoder passwordEncoder;
//
//
//    @Override
//    public AuthResponseDTO register(RegisterRequestDTO request) {
//        // Vérifie si l'email existe déjà en base
//        if ( utilisateurRepository.findByEmail(request.getEmail()).isPresent()) {
//            throw new BadRequestException("Email déjà utilisé");
//        }
//
//        // Créer l'utilisateur
//        Utilisateur utilisateur = Utilisateur.builder()
//                .nom(request.getNom())
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .role(request.getRole())
//                .build();
//        utilisateurRepository.save(utilisateur);
//
//        // Génèrer le token
//        String token = jwtService.generateToken(utilisateur);
//
//        // Retourner le token
//        return new AuthResponseDTO(token);
//    }
//
//    @Override
//    public AuthResponseDTO login(AuthRequestDTO request) {
//
//        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new BadRequestException("Utilisateur non trouve"));
//        if (!passwordEncoder.matches(request.getPassword(), utilisateur.getPassword())) {
//            throw new BadRequestException("Mot de passe incorrect");
//        }
//
//        String token = jwtService.generateToken(utilisateur);
//        return new AuthResponseDTO(token);
//    }
//
//}
