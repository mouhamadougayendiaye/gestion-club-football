package com.example.gestionclubfootball.specification;

import com.example.gestionclubfootball.entity.equipe.Equipe;
import com.example.gestionclubfootball.enums.equipe.Categorie;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class EquipeSpecification {

    public static Specification<Equipe> filtrer(
            String nom,
            Categorie categorie) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (nom != null && !nom.isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("nom")),
                        "%" + nom.toLowerCase() + "%"
                ));
            }

            if (categorie != null) {
                predicates.add(criteriaBuilder.equal(root.get("categorie"), categorie));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}