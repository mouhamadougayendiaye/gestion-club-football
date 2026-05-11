// Exception pour les violations metier : ressource en conflit (HTTP 409).
//
// Usage : numero deja utilise dans l'equipe, doublon detecte avant save, etc.

package com.example.gestionclubfootball.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
