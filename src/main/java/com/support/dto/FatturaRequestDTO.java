package com.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// In genere la Fattura viene generata automaticamente dal Service quando
// un Pagamento passa a stato COMPLETATO (es. tramite un listener sul
// cambio di stato). Questo DTO serve solo per l'eventuale caso di
// generazione manuale/amministrativa da parte di un operatore.
public record FatturaRequestDTO(

        @NotNull(message = "Il pagamento è obbligatorio")
        Long idPagamento,

        @NotBlank(message = "Il numero fattura è obbligatorio")
        @Size(max = 30)
        String numero,

        @Size(max = 255)
        String descrizione

) {}
