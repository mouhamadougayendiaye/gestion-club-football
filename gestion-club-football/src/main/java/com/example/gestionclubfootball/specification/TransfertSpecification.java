package com.example.gestionclubfootball.specification;

import com.example.gestionclubfootball.entity.transfert.Transfert;
import com.example.gestionclubfootball.enums.transfert.TypeTransfert;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransfertSpecification {

    public static Specification<Transfert> filtrer(
            TypeTransfert type,
            String clubDestination,
            LocalDate dateDebut,
            LocalDate dateFin,
            Long joueurId) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }

            if (clubDestination != null && !clubDestination.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("clubDestination")),
                        "%" + clubDestination.toLowerCase() + "%"
                ));
            }

            if (dateDebut != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dateTransfert"), dateDebut));
            }

            if (dateFin != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dateTransfert"), dateFin));
            }

            if (joueurId != null) {
                predicates.add(criteriaBuilder.equal(root.get("joueur").get("id"), joueurId));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}