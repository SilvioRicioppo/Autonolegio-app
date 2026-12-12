package com.support.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record NoleggioConclusioneDTO(

        @NotNull(message = "I km finali sono obbligatori")
        @PositiveOrZero(message = "I km non possono essere negativi")
        Integer kmFinali

) {}
