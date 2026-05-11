package com.example.gestionclubfootball.repository.staff;

import com.example.gestionclubfootball.entity.staff.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
    List<Administrateur> findByEquipeId(Long equipeId);
    List<Administrateur> findByRole(String role);
}
