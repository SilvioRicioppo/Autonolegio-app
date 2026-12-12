package com.support.dto;



public record VeicoloSummaryDTO(
        Long id,
        String marca,
        String modello,
        String nomeSegmento,
        double tariffaGiornaliera,
        String cittaFiliale,
        boolean disponibile
) {}
