package support.dto;


import entities.MetodoPagamento;
import entities.StatoPagamento;

public record PagamentoResponseDTO(
        Long id,
        Long idNoleggio,
        double importo,
        MetodoPagamento metodo,
        StatoPagamento stato,
        Long idFattura // null se la fattura non è stata ancora generata
) {}
