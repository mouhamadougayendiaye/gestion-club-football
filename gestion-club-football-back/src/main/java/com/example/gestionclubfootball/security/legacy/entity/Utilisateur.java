//package com.example.gestionclubfootball.security.legacy.entity;
//
//
//import com.example.gestionclubfootball.security.legacy.enums.Role;
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//
//import java.util.Collection;
//import java.util.List;
//
//@Entity
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//
//public class Utilisateur implements UserDetails{
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//    private String nom;
//    private String email;
//    private String password;
//
//    @Enumerated(EnumType.STRING)
//    private Role role;
//
//    @Override
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
//    }
//
//    @Override
//    public String getUsername() {
//        return email;
//    }
//
//    @Override
//    public boolean isAccountNonExpired() {// le compte n'est pas expiré
//        return true;
//    }
//
//    @Override
//    public boolean isAccountNonLocked() {// le compte n'est pas verrouillé
//        return true;
//    }
//
//    @Override
//    public boolean isCredentialsNonExpired() {//le mot de passe n'est pas expiré
//
//        return true;
//    }
//
//    @Override
//    public boolean isEnabled() {// le compte est actif
//        return true;
//    }
//
//}