package com.support.dto;


import jakarta.validation.constraints.*;

public record VeicoloRequestDTO(

        @NotBlank(message = "La targa è obbligatoria")
        @Pattern(regexp = "^[A-Z]{2}\\d{3}[A-Z]{2}$", message = "Formato targa non valido (es. AB123CD)")
        String targa,

        @NotBlank(message = "La marca è obbligatoria")
        @Size(max = 50)
        String marca,

        @NotBlank(message = "Il modello è obbligatorio")
        @Size(max = 50)
        String modello,

        @Size(max = 255)
        String descrizione,

        @NotNull(message = "Specificare se il veicolo è disponibile")
        Boolean disponibile,

        @NotNull(message = "Il segmento è obbligatorio")
        Long idSegmento,

        @NotNull(message = "La filiale/sede è obbligatoria")
        Long idFiliale,

        @NotNull(message = "I km sono obbligatori")
        @PositiveOrZero(message = "I km non possono essere negativi")
        Integer km

) {}
