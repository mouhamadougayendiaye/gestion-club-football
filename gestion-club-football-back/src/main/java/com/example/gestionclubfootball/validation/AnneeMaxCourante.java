// Annotation Bean Validation pour : "l'annee doit etre <= annee courante".
//
// POURQUOI un validator custom ?
// L'ancien code avait @Max(2026) en dur. Devient obsolete en 2027.
// Solution : un validator qui appelle LocalDate.now().getYear() a chaque validation.

package com.example.gestionclubfootball.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = AnneeMaxCouranteValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface AnneeMaxCourante {
    String message() default "L'annee de creation ne peut pas depasser l'annee en cours";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
