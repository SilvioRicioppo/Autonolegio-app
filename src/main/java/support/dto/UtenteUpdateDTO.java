package support.dto;

import jakarta.validation.constraints.Pattern;

// Niente creazione manuale: l'Utente viene creato via provisioning JIT al primo
// login Keycloak. Qui solo i campi anagrafici che l'utente può aggiornare.
// Email e codice fiscale restano gestiti da Keycloak / non modificabili liberamente.
public record UtenteUpdateDTO(

        @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "Numero di telefono non valido")
        String telefono

) {}
