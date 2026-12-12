package com.services;


import com.support.dto.VeicoloRequestDTO;
import com.support.dto.VeicoloResponseDTO;
import com.support.dto.VeicoloSummaryDTO;
import com.entities.Filiale;
import com.entities.Segmento;
import com.entities.Veicolo;
import com.support.mapper.VeicoloMapper;
import com.support.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.repository.FilialeRepository;
import com.repository.SegmentoRepository;
import com.repository.VeicoloRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VeicoloService {

    private final VeicoloRepository veicoloRepository;
    private final SegmentoRepository segmentoRepository;
    private final FilialeRepository filialeRepository;
    private final VeicoloMapper veicoloMapper;

    public List<VeicoloSummaryDTO> findAll() {
        return veicoloRepository.findAll().stream()
                .map(veicoloMapper::toSummaryDto)
                .toList();
    }

    public VeicoloResponseDTO findById(Long id) {
        Veicolo veicolo = getVeicoloOrThrow(id);
        return veicoloMapper.toResponseDto(veicolo);
    }

    public List<VeicoloSummaryDTO> findDisponibiliPerPeriodo(
            LocalDate dataInizio, LocalDate dataFine, Long idSegmento, Long idFiliale) {

        if (dataInizio.isAfter(dataFine)) {
            throw new IllegalArgumentException("La data di inizio non può essere successiva alla data di fine");
        }
        if (dataInizio.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La data di inizio non può essere nel passato");
        }

        return veicoloRepository.findDisponibiliPerPeriodo(dataInizio, dataFine, idSegmento, idFiliale)
                .stream()
                .map(veicoloMapper::toSummaryDto)
                .toList();
    }

    @Transactional
    public VeicoloResponseDTO create(VeicoloRequestDTO dto) {
        if (veicoloRepository.existsByTarga(dto.targa())) {
            throw new IllegalArgumentException("Esiste già un veicolo con targa " + dto.targa());
        }

        Veicolo veicolo = veicoloMapper.toEntity(dto);
        veicolo.setSegmento(veicolo.getSegmento());
        veicolo.setSede(veicolo.getSede());

        Veicolo salvato = veicoloRepository.save(veicolo);
        return veicoloMapper.toResponseDto(salvato);
    }

    @Transactional
    public VeicoloResponseDTO update(Long id, VeicoloRequestDTO dto) {
        Veicolo veicolo = getVeicoloOrThrow(id);

        // se la targa cambia, verifica che la nuova non sia già in uso da un altro veicolo
        if (!veicolo.getTarga().equals(dto.targa()) && veicoloRepository.existsByTarga(dto.targa())) {
            throw new IllegalArgumentException("Esiste già un veicolo con targa " + dto.targa());
        }

        veicoloMapper.updateEntityFromDto(dto, veicolo);
        veicolo.setSegmento(getSegmentoOrThrow(dto.idSegmento()));
        veicolo.setSede(getFilialeOrThrow(dto.idFiliale()));

        return veicoloMapper.toResponseDto(veicolo); // dirty checking: JPA salva in automatico a fine transazione
    }

    @Transactional
    public void delete(Long id) {
        Veicolo veicolo = getVeicoloOrThrow(id);

        if (!veicolo.getNoleggi().isEmpty()) {
            throw new IllegalArgumentException(
                    "Impossibile eliminare il veicolo: esistono noleggi associati. Impostalo come non disponibile.");
        }

        veicoloRepository.delete(veicolo);
    }

    // --- metodi di supporto privati ---

    private Veicolo getVeicoloOrThrow(Long id) {
        return veicoloRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Veicolo", id));
    }

    private Segmento getSegmentoOrThrow(Long id) {
        return segmentoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Segmento", id));
    }

    private Filiale getFilialeOrThrow(Long id) {
        return filialeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Filiale", id));
    }
}
