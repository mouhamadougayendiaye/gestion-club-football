package com.example.gestionclubfootball.repository.entraineur;

import com.example.gestionclubfootball.entity.entraineur.Entraineur;
import com.example.gestionclubfootball.enums.staff.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntraineurRepository extends JpaRepository<Entraineur, Long> {
    List<Entraineur> findByEquipeId(Long equipeId);
    List<Entraineur> findBySpecialite(Specialite specialite);
}
