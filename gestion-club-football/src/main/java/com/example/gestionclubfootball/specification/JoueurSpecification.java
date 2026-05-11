package com.example.gestionclubfootball.specification;

import com.example.gestionclubfootball.entity.joueur.Joueur;
import com.example.gestionclubfootball.enums.joueur.Poste;
import com.example.gestionclubfootball.enums.joueur.Situation;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class JoueurSpecification {

    public static Specification<Joueur> filtrer(
            String nom,
            Poste poste,
            Situation situation,
            Long equipeId) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (nom != null && !nom.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("nom")),
                        "%" + nom.toLowerCase() + "%"
                ));
            }

            if (poste != null) {
                predicates.add(criteriaBuilder.equal(root.get("poste"), poste));
            }

            if (situation != null) {
                predicates.add(criteriaBuilder.equal(root.get("situation"), situation));
            }

            if (equipeId != null) {
                predicates.add(criteriaBuilder.equal(
                        root.get("equipe").get("id"), equipeId
                ));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}