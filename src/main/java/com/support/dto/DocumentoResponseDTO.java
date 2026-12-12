package com.support.dto;


import com.entities.TipoDocumento;

import java.time.LocalDate;

public record DocumentoResponseDTO(
        Long id,
        TipoDocumento tipo,
        LocalDate scadenza,
        String numero,
        boolean scaduto
) {}
