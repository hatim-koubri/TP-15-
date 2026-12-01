package com.example.banque_service.dto;

import com.example.banque_service.entites.TypeCompte;

public record CompteRequest(Double solde, String dateCreation, TypeCompte type) {
}
