//package com.example.gestionclubfootball.security.legacy.dto;
//
//
//import com.example.gestionclubfootball.security.legacy.enums.Role;
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//public class RegisterRequestDTO {
//    @NotBlank(message = "Le nom est obligatoire")
//    private String nom;
//
//    @Email(message = "L'email n'est pas valide")
//    @NotBlank(message = "L'email est obligatoire")
//    private String email;
//
//    @NotBlank(message = "Le mot de passe est obligatoire")
//    private String password;
//
//    @NotNull(message = "Le rôle est obligatoire")
//    private Role role;
//}