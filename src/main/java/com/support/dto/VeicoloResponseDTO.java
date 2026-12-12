package com.support.dto;


public record VeicoloResponseDTO(
        Long id,
        String targa,
        String marca,
        String modello,
        String descrizione,
        boolean disponibile,
        Integer km,
        Long idSegmento,
        String nomeSegmento,
        double tariffaGiornaliera,
        Long idFiliale,
        String nomeFiliale,
        String cittaFiliale
) {}
