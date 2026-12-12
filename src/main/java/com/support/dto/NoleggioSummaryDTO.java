package com.support.dto;



import com.entities.StatoNoleggio;

import java.time.LocalDate;

public record NoleggioSummaryDTO(
        Long id,
        LocalDate dataRitiro,
        LocalDate dataConsegna,
        double importo,
        StatoNoleggio stato,
        String descrizioneVeicolo
) {}
