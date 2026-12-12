package com.support.dto;

import java.time.LocalDate;

public record UtenteResponseDTO(
        Long id,
        String codiceFiscale,
        String nome,
        String cognome,
        String telefono,
        String email,
        LocalDate dataNascita,
        int numeroDocumenti,
        int numeroNoleggi
) {}
