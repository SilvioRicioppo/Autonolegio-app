package com.support.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

// Niente "importo" o "stato": li calcola/assegna il Service.
// Niente "idUtente": ricavato dal token JWT.
public record NoleggioRequestDTO(

        @NotNull(message = "Il veicolo è obbligatorio")
        Long idVeicolo,

        @NotNull(message = "La sede di ritiro è obbligatoria")
        Long idSedeRitiro,

        @NotNull(message = "La sede di consegna è obbligatoria")
        Long idSedeConsegna,

        @NotNull(message = "La data di ritiro è obbligatoria")
        @FutureOrPresent(message = "La data di ritiro non può essere nel passato")
        LocalDate dataRitiro,

        @NotNull(message = "La data di consegna è obbligatoria")
        @Future(message = "La data di consegna deve essere futura")
        LocalDate dataConsegna

) {}
