package com.support.dto;


import com.entities.StatoNoleggio;

import java.time.LocalDate;
import java.util.List;

public record NoleggioResponseDTO(
        Long id,
        LocalDate dataRitiro,
        String nomeSedeRitiro,
        LocalDate dataConsegna,
        String nomeSedeConsegna,
        double importo,
        StatoNoleggio stato,
        Long idVeicolo,
        String descrizioneVeicolo, // es. "Fiat Panda - AB123CD"
        Long idUtente,
        String nomeUtente,
        List<PagamentoResponseDTO> pagamenti
) {}
