package com.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FilialeRequestDTO(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(max = 100)
        String nome,

        @NotBlank(message = "La città è obbligatoria")
        @Size(max = 100)
        String citta,

        @NotBlank(message = "L'indirizzo è obbligatorio")
        @Size(max = 150)
        String indirizzo,

        @Size(max = 20)
        String telefono,

        Boolean attiva

) {}
