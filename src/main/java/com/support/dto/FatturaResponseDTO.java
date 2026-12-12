package com.support.dto;


import java.math.BigDecimal;

public record FatturaResponseDTO(
        Long id,
        String numero,
        String descrizione,
        Long idPagamento,
        BigDecimal importoPagamento
) {}
