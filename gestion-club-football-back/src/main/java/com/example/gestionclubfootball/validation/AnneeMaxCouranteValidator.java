// Implementation : verifie que la valeur int passee <= annee courante.
//
// initialize() : appele une fois au demarrage, rien a faire.
// isValid() : appele a chaque validation. On lit l'annee courante dynamiquement.

package com.example.gestionclubfootball.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class AnneeMaxCouranteValidator implements ConstraintValidator<AnneeMaxCourante, Integer> {

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        // null = laisse passer (un autre validator s'occupera de @NotNull si besoin).
        if (value == null) return true;
        return value <= LocalDate.now().getYear();
    }
}
