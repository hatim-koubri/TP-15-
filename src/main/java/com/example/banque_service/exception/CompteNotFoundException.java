package com.example.banque_service.exception;

public class CompteNotFoundException extends RuntimeException {
    public CompteNotFoundException(Long id) {
        super("Compte " + id + " not found");
    }
}
