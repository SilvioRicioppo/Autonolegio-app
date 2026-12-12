package com.support.dto;


import com.entities.MetodoPagamento;
import com.entities.StatoPagamento;

public record PagamentoResponseDTO(
        Long id,
        Long idNoleggio,
        double importo,
        MetodoPagamento metodo,
        StatoPagamento stato,
        Long idFattura // null se la fattura non è stata ancora generata
) {}
