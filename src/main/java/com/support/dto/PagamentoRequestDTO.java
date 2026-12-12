package com.support.dto;

import com.entities.MetodoPagamento;
import jakarta.validation.constraints.NotNull;

// Niente "stato": lo assegna il Service in base all'esito
// della chiamata al gateway di pagamento (es. Stripe).
// Niente "importo": va preso dal Noleggio associato, non deve poterlo
// scegliere il client (altrimenti si potrebbe pagare meno del dovuto).
public record PagamentoRequestDTO(

        @NotNull(message = "Il noleggio è obbligatorio")
        Long idNoleggio,

        @NotNull(message = "Il metodo di pagamento è obbligatorio")
        MetodoPagamento metodo

) {}
