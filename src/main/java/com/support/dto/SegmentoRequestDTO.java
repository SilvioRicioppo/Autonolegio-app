package com.support.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SegmentoRequestDTO(

        @NotBlank(message = "Il nome è obbligatorio")
        @Size(max = 50)
        String nome,

        @NotNull(message = "La tariffa è obbligatoria")
        @DecimalMin(value = "0.01", message = "La tariffa deve essere maggiore di zero")
        double tariffa

) {}
