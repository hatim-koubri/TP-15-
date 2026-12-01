package com.example.banque_service.controllers;

import com.example.banque_service.dto.CompteRequest;
import com.example.banque_service.dto.SoldeStats;
import com.example.banque_service.entites.Compte;
import com.example.banque_service.exception.CompteNotFoundException;
import com.example.banque_service.repository.CompteRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class CompteControllerGraphQL {
    private final CompteRepository compteRepository;

    public CompteControllerGraphQL(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument("id") Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new CompteNotFoundException(id));
    }

    @QueryMapping
    public SoldeStats totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        return new SoldeStats(count, sum, count == 0 ? 0 : sum / count);
    }

    @MutationMapping
    @Transactional
    public Compte saveCompte(@Argument("compte") CompteRequest request) {
        if (request == null || request.solde() == null || request.dateCreation() == null || request.type() == null) {
            throw new IllegalArgumentException("solde, dateCreation et type sont obligatoires");
        }

        Compte compte = new Compte();
        compte.setSolde(request.solde());
        compte.setDateCreation(parseDate(request.dateCreation()));
        compte.setType(request.type());
        return compteRepository.save(compte);
    }

    private Date parseDate(String value) {
        try {
            return Date.valueOf(LocalDate.parse(value));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("dateCreation doit être au format YYYY-MM-DD");
        }
    }
}
