package services;

import entities.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.DocumentoRepository;
import repository.FilialeRepository;
import repository.NoleggioRepository;
import repository.VeicoloRepository;
import security.CurrentUserService;
import support.dto.NoleggioConclusioneDTO;
import support.dto.NoleggioRequestDTO;
import support.dto.NoleggioResponseDTO;
import support.dto.NoleggioSummaryDTO;
import support.exception.BusinessException;
import support.exception.ResourceNotFoundException;
import support.mapper.NoleggioMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoleggioService {

    // Regole di business: adattale alle politiche della tua azienda
    private static final int ETA_MINIMA = 21;
    private static final long DURATA_MAX_GIORNI = 90;

    private final NoleggioRepository noleggioRepository;
    private final VeicoloRepository veicoloRepository;
    private final FilialeRepository filialeRepository;
    private final DocumentoRepository documentoRepository;
    private final NoleggioMapper noleggioMapper;
    private final CurrentUserService currentUserService;

    // ---------- letture ----------

    @Transactional // getCurrentUtente può creare l'utente al primo accesso
    public List<NoleggioSummaryDTO> findMiei() {
        Long idUtente = currentUserService.getCurrentUtente().getIdUtente();
        return noleggioRepository.findByUtente_IdUtenteOrderByDataRitiroDesc(idUtente).stream()
                .map(noleggioMapper::toSummaryDto).toList();
    }

    /** Solo admin. */
    public List<NoleggioSummaryDTO> findAll(StatoNoleggio stato) {
        List<Noleggio> noleggi = (stato == null)
                ? noleggioRepository.findAllByOrderByDataRitiroDesc()
                : noleggioRepository.findByStatoOrderByDataRitiroDesc(stato);
        return noleggi.stream().map(noleggioMapper::toSummaryDto).toList();
    }

    public NoleggioResponseDTO findById(Long id) {
        Noleggio noleggio = getOrThrow(id);
        currentUserService.assertOwnerOrAdmin(noleggio.getUtente().getIdUtente());
        return noleggioMapper.toResponseDto(noleggio);
    }

    // ---------- scritture ----------

    @Transactional
    public NoleggioResponseDTO create(NoleggioRequestDTO dto) {
        Utente utente = currentUserService.getCurrentUtente();
        validaProfilo(utente, dto);
        validaDate(dto);

        // Lock pessimistico sul veicolo: due prenotazioni simultanee vengono serializzate,
        // quindi il controllo di sovrapposizione qui sotto è affidabile.
        Veicolo veicolo = veicoloRepository.findByIdForUpdate(dto.idVeicolo())
                .orElseThrow(() -> ResourceNotFoundException.of("Veicolo", dto.idVeicolo()));

        if (!veicolo.isDisponibile()) {
            throw new BusinessException("Il veicolo non è disponibile al noleggio");
        }
        if (noleggioRepository.countSovrapposizioni(veicolo.getIdVeicolo(), dto.dataRitiro(), dto.dataConsegna()) > 0) {
            throw new BusinessException("Il veicolo è già prenotato nel periodo scelto");
        }

        Filiale sedeRitiro = getFilialeAttiva(dto.idSedeRitiro());
        Filiale sedeConsegna = getFilialeAttiva(dto.idSedeConsegna());

        // Semplificazione: il ritiro avviene nella filiale in cui il veicolo si trova ora.
        // Per gestire prenotazioni future con spostamenti tra filiali servirebbe tracciare la posizione prevista.
        if (!veicolo.getSede().getIdFiliale().equals(sedeRitiro.getIdFiliale())) {
            throw new BusinessException("Il veicolo non è disponibile presso la filiale di ritiro scelta");
        }

        Noleggio noleggio = noleggioMapper.toEntity(dto);
        noleggio.setUtente(utente);
        noleggio.setVeicolo(veicolo);
        noleggio.setSedeRitiro(sedeRitiro);
        noleggio.setSedeConsegna(sedeConsegna);
        noleggio.setStato(StatoNoleggio.PRENOTATO);
        noleggio.setImporto(calcolaImporto(veicolo, dto.dataRitiro(), dto.dataConsegna()));

        return noleggioMapper.toResponseDto(noleggioRepository.save(noleggio));
    }

    /** Il proprietario (o un admin) può annullare un noleggio ancora PRENOTATO. */
    @Transactional
    public NoleggioResponseDTO annulla(Long id) {
        Noleggio noleggio = getOrThrow(id);
        currentUserService.assertOwnerOrAdmin(noleggio.getUtente().getIdUtente());

        if (noleggio.getStato() != StatoNoleggio.PRENOTATO) {
            throw new BusinessException("Si può annullare solo un noleggio in stato PRENOTATO");
        }
        noleggio.setStato(StatoNoleggio.ANNULLATO);

        // I pagamenti già incassati risultano rimborsati.
        // TODO: chiamare il gateway di pagamento per il rimborso effettivo.
        noleggio.getPagamenti().stream()
                .filter(p -> p.getStato() == StatoPagamento.COMPLETATO)
                .forEach(p -> p.setStato(StatoPagamento.RIMBORSATO));

        return noleggioMapper.toResponseDto(noleggio);
    }

    /** Admin: consegna delle chiavi, PRENOTATO -> IN_CORSO. */
    @Transactional
    public NoleggioResponseDTO avvia(Long id) {
        Noleggio noleggio = getOrThrow(id);
        if (noleggio.getStato() != StatoNoleggio.PRENOTATO) {
            throw new BusinessException("Si può avviare solo un noleggio in stato PRENOTATO");
        }
        if (LocalDate.now().isBefore(noleggio.getDataRitiro())) {
            throw new BusinessException("Il noleggio non può iniziare prima della data di ritiro");
        }
        noleggio.setStato(StatoNoleggio.IN_CORSO);
        return noleggioMapper.toResponseDto(noleggio);
    }

    /** Admin: riconsegna, IN_CORSO -> CONCLUSO. Aggiorna km e filiale del veicolo. */
    @Transactional
    public NoleggioResponseDTO concludi(Long id, NoleggioConclusioneDTO dto) {
        Noleggio noleggio = getOrThrow(id);
        if (noleggio.getStato() != StatoNoleggio.IN_CORSO) {
            throw new BusinessException("Si può concludere solo un noleggio in stato IN_CORSO");
        }
        Veicolo veicolo = noleggio.getVeicolo();
        if (dto.kmFinali() < veicolo.getKm()) {
            throw new BusinessException("I km finali non possono essere inferiori ai km attuali (" + veicolo.getKm() + ")");
        }
        veicolo.setKm(dto.kmFinali());
        veicolo.setSede(noleggio.getSedeConsegna());
        noleggio.setStato(StatoNoleggio.CONCLUSO);
        return noleggioMapper.toResponseDto(noleggio);
    }

    // ---------- regole di business ----------

    private void validaProfilo(Utente utente, NoleggioRequestDTO dto) {
        if (utente.getCodiceFiscale() == null || utente.getDataNascita() == null) {
            throw new BusinessException(
                    "Completa il profilo (codice fiscale e data di nascita) prima di prenotare");
        }
        if (Period.between(utente.getDataNascita(), dto.dataRitiro()).getYears() < ETA_MINIMA) {
            throw new BusinessException("Età minima per il noleggio: " + ETA_MINIMA + " anni");
        }
        // La patente deve essere valida per tutta la durata del noleggio
        boolean patenteValida = documentoRepository.existsByUtente_IdUtenteAndTipoAndScadenzaGreaterThanEqual(
                utente.getIdUtente(), TipoDocumento.PATENTE, dto.dataConsegna());
        if (!patenteValida) {
            throw new BusinessException("Serve una patente valida fino alla data di consegna");
        }
    }

    private void validaDate(NoleggioRequestDTO dto) {
        if (dto.dataConsegna().isBefore(dto.dataRitiro())) {
            throw new BusinessException("La data di consegna non può precedere quella di ritiro");
        }
        long giorni = ChronoUnit.DAYS.between(dto.dataRitiro(), dto.dataConsegna());
        if (giorni > DURATA_MAX_GIORNI) {
            throw new BusinessException("Durata massima del noleggio: " + DURATA_MAX_GIORNI + " giorni");
        }
    }

    /** importo = tariffa giornaliera del segmento x numero di giorni (minimo 1). */
    private BigDecimal calcolaImporto(Veicolo veicolo, LocalDate ritiro, LocalDate consegna) {
        long giorni = Math.max(1, ChronoUnit.DAYS.between(ritiro, consegna));
        return veicolo.getSegmento().getTariffa()
                .multiply(BigDecimal.valueOf(giorni))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Filiale getFilialeAttiva(Long id) {
        Filiale filiale = filialeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Filiale", id));
        if (!filiale.isAttiva()) {
            throw new BusinessException("La filiale " + filiale.getNome() + " non è attiva");
        }
        return filiale;
    }

    private Noleggio getOrThrow(Long id) {
        return noleggioRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Noleggio", id));
    }
}
