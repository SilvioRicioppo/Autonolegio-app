package com.support.dto;

public record FilialeResponseDTO(
        Long id,
        String nome,
        String citta,
        String indirizzo,
        String telefono,
        boolean attiva,
        int numeroVeicoli
) {}
