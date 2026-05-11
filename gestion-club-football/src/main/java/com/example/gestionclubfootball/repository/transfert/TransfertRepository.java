package com.example.gestionclubfootball.repository.transfert;

import com.example.gestionclubfootball.entity.transfert.Transfert;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransfertRepository extends JpaRepository<Transfert, Long>, JpaSpecificationExecutor<Transfert> {
    List<Transfert> findByJoueurId(Long joueurId);
    List<Transfert> findByType(TypeTransfert type);
    List<Transfert> findByClubDestination(String clubDestination);
}
