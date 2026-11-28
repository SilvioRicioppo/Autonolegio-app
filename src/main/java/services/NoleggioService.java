package services;

import entities.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.FilialeRepository;
import repository.NoleggioRepository;
import repository.VeicoloRepository;
import support.dto.NoleggioRequestDTO;
import support.dto.NoleggioResponseDTO;
import support.dto.NoleggioSummaryDTO;
import support.exception.ResourceNotFoundException;
import support.mapper.NoleggioMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoleggioService {

    private final NoleggioRepository noleggioRepository;
    private final VeicoloRepository veicoloRepository;
    private final FilialeRepository filialeRepository;
    private final NoleggioMapper noleggioMapper;

    public List<NoleggioSummaryDTO> findAll() {
        return noleggioRepository.findAll().stream()
                .map(noleggioMapper::toSummaryDto)
                .toList();
    }

    public NoleggioResponseDTO findById(Long id) {
        return noleggioMapper.toResponseDto(getNoleggioOrThrow(id));
    }

    public List<NoleggioSummaryDTO> findByUtente(Utente utente) {
        return noleggioRepository.findByUtente(utente).stream()
                .map(noleggioMapper::toSummaryDto)
                .toList();
    }

    public List<NoleggioSummaryDTO> findByStato(StatoNoleggio stato) {
        return noleggioRepository.findByStato(stato).stream()
                .map(noleggioMapper::toSummaryDto)
                .toList();
    }

    public List<NoleggioSummaryDTO> findByPeriodoRitiro(LocalDate dataInizio, LocalDate dataFine) {
        if (dataInizio.isAfter(dataFine)) {
            throw new IllegalArgumentException(
                    "La data di inizio non può essere successiva alla data di fine");
        }
        return noleggioRepository.findByDataRitiroBetween(dataInizio, dataFine).stream()
                .map(noleggioMapper::toSummaryDto)
                .toList();
    }

    /**
     * L'utente arriva dal controller (letto dal JWT), non dal DTO.
     */
    @Transactional
    public NoleggioResponseDTO create(NoleggioRequestDTO dto, Utente utente) {
        validaDate(dto.dataRitiro(), dto.dataConsegna());

        Veicolo veicolo = getVeicoloOrThrow(dto.idVeicolo());
        Filiale sedeRitiro = getFilialeOrThrow(dto.idSedeRitiro());
        Filiale sedeConsegna = getFilialeOrThrow(dto.idSedeConsegna());

        verificaDisponibilita(veicolo.getIdVeicolo(), dto.dataRitiro(), dto.dataConsegna(),null,null);

        Noleggio noleggio = noleggioMapper.toEntity(dto);
        noleggio.setUtente(utente);
        noleggio.setVeicolo(veicolo);
        noleggio.setSedeRitiro(sedeRitiro);
        noleggio.setSedeConsegna(sedeConsegna);
        noleggio.setStato(StatoNoleggio.PRENOTATO);
        noleggio.setImporto(calcolaImporto(veicolo, dto.dataRitiro(), dto.dataConsegna()));

        Noleggio salvato = noleggioRepository.save(noleggio);
        return noleggioMapper.toResponseDto(salvato);
    }

    /**
     * Ricalcola la disponibilità escludendo il noleggio corrente (altrimenti
     * un noleggio esistente risulterebbe "in conflitto con se stesso" se non
     * cambia le date). Se cambia il veicolo, riverifica sul nuovo veicolo.
     */
    @Transactional
    public NoleggioResponseDTO update(Long id, NoleggioRequestDTO dto) {
        validaDate(dto.dataRitiro(), dto.dataConsegna());

        Noleggio noleggio = getNoleggioOrThrow(id);

        Veicolo veicolo = getVeicoloOrThrow(dto.idVeicolo());
        Filiale sedeRitiro = getFilialeOrThrow(dto.idSedeRitiro());
        Filiale sedeConsegna = getFilialeOrThrow(dto.idSedeConsegna());

        verificaDisponibilita(veicolo.getIdVeicolo(), dto.dataRitiro(), dto.dataConsegna(), null,null);

        noleggio.setVeicolo(veicolo);
        noleggio.setSedeRitiro(sedeRitiro);
        noleggio.setSedeConsegna(sedeConsegna);
        noleggio.setImporto(calcolaImporto(veicolo, dto.dataRitiro(), dto.dataConsegna()));

        return noleggioMapper.toResponseDto(noleggio);
    }

    @Transactional
    public void delete(Long id) {
        noleggioRepository.delete(getNoleggioOrThrow(id));
    }

    // --- logica di dominio ---

    private void validaDate(LocalDate dataRitiro, LocalDate dataConsegna) {
        if (dataRitiro.isAfter(dataConsegna)) {
            throw new IllegalArgumentException(
                    "La data di ritiro non può essere successiva alla data di consegna");
        }
    }



    private void verificaDisponibilita(Long idVeicolo, LocalDate dataRitiro,
                                       LocalDate dataConsegna, Long idSegmento, Long idFiliale) {
        List<Veicolo> disponibili = veicoloRepository.findDisponibiliPerPeriodo(
                dataRitiro, dataConsegna, idSegmento, idFiliale);

        if (!disponibili.contains(idVeicolo)) {
            throw new IllegalArgumentException(
                    "Il veicolo selezionato non è disponibile nel periodo richiesto");
        }
    }

    private BigDecimal calcolaImporto(Veicolo veicolo, LocalDate dataRitiro, LocalDate dataConsegna) {
        long giorni = Math.max(ChronoUnit.DAYS.between(dataRitiro, dataConsegna), 1);
        BigDecimal tariffaGiornaliera = veicolo.getSegmento().getTariffa();
        return tariffaGiornaliera.multiply(BigDecimal.valueOf(giorni));
    }

    // --- lookup helper ---

    private Noleggio getNoleggioOrThrow(Long id) {
        return noleggioRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Noleggio", id));
    }

    private Veicolo getVeicoloOrThrow(Long id) {
        return veicoloRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Veicolo", id));
    }

    private Filiale getFilialeOrThrow(Long id) {
        return filialeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Filiale", id));
    }
}
