//package com.example.gestionclubfootball.security.legacy.auth;
//
//import com.example.gestionclubfootball.security.legacy.dto.AuthRequestDTO;
//import com.example.gestionclubfootball.security.legacy.dto.AuthResponseDTO;
//import com.example.gestionclubfootball.security.legacy.dto.RegisterRequestDTO;
//import com.example.gestionclubfootball.security.legacy.service.AuthService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/auth")
//@RequiredArgsConstructor
//@Tag(name = "Authentification", description = "Endpoints d'authentification")
//public class AuthController {
//
//    private final AuthService authService;
//
//    @PostMapping("/register")
//    @Operation(summary = "Créer un compte")
//    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
//    }
//
//    @PostMapping("/login")
//    @Operation(summary = "Se connecter")
//    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
//        return ResponseEntity.ok(authService.login(request));
//    }
//}