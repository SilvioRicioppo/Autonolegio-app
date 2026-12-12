package com.support.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

// Niente creazione manuale: l'Utente viene creato via provisioning JIT al primo
// login Keycloak. Qui solo i campi anagrafici che l'utente può aggiornare.
// Email e codice fiscale restano gestiti da Keycloak / non modificabili liberamente.
public record UtenteUpdateDTO(

        @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "Numero di telefono non valido")
        String telefono,

        @Pattern(regexp = "^[A-Z]{6}[0-9LMNPQRSTUV]{2}[ABCDEHLMPRST][0-9LMNPQRSTUV]{2}[A-Z][0-9LMNPQRSTUV]{3}[A-Z]$",
                message = "Codice fiscale non valido (maiuscolo, 16 caratteri)")
        String codiceFiscale,

        @Past(message = "La data di nascita deve essere nel passato")
        LocalDate dataNascita

){}
