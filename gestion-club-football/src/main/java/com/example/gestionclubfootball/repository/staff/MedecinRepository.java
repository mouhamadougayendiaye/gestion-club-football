package com.example.gestionclubfootball.repository.staff;

import com.example.gestionclubfootball.entity.staff.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedecinRepository extends JpaRepository<Medecin, Long> {
    List<Medecin> findByEquipeId(Long equipeId);
}
