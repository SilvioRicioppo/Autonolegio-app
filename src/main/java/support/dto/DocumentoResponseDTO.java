package support.dto;


import entities.TipoDocumento;

import java.time.LocalDate;

public record DocumentoResponseDTO(
        Long id,
        TipoDocumento tipo,
        LocalDate scadenza,
        String numero,
        boolean scaduto
) {}
