package com.example.gestionclubfootball.specification;

import com.example.gestionclubfootball.entity.match.Match;
import com.example.gestionclubfootball.enums.match.StatutMatch;
import com.example.gestionclubfootball.enums.match.TypeMatch;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MatchSpecification {

    public static Specification<Match> filtrer(
            String lieu,
            StatutMatch statut,
            TypeMatch typeMatch,
            LocalDate dateDebut,
            LocalDate dateFin) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (lieu != null && !lieu.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("lieu")),
                        "%" + lieu.toLowerCase() + "%"
                ));
            }

            if (statut != null) {
                predicates.add(criteriaBuilder.equal(root.get("statut"), statut));
            }

            if (typeMatch != null) {
                predicates.add(criteriaBuilder.equal(root.get("typeMatch"), typeMatch));
            }

            if (dateDebut != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dateMatch"), dateDebut));
            }

            if (dateFin != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dateMatch"), dateFin));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}