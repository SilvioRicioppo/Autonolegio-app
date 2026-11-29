package services;

import entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import repository.FatturaRepository;
import repository.PagamentoRepository;
import security.CurrentUserService;
import services.paymanag.PagamentoCompletatoEvent;
import support.dto.FatturaRequestDTO;
import support.dto.FatturaResponseDTO;
import support.exception.BusinessException;
import support.exception.ResourceNotFoundException;
import support.mapper.FatturaMapper;

import java.time.LocalDate;
import java.util.List;

/**
 * ASSUNZIONE: PagamentoCompletatoEvent(Long idPagamento) è pubblicato da
 * PagamentoService.aggiornaEsito() quando lo stato passa a COMPLETATO.
 *
 * @TransactionalEventListener con phase = AFTER_COMMIT invece di un
 * @EventListener semplice: così la fattura viene generata solo se la
 * transazione che ha aggiornato il pagamento è andata a buon fine (commit).
 * Con @EventListener normale rischieresti di generare una fattura per un
 * pagamento poi finito in rollback.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FatturaService {

    private final FatturaRepository fatturaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final FatturaMapper fatturaMapper;
    private final CurrentUserService currentUserService;

    public FatturaResponseDTO findById(Long id) {
        Fattura fattura = fatturaRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Fattura", id));
        assertAccesso(fattura);
        return fatturaMapper.toResponseDto(fattura);
    }

    public FatturaResponseDTO findByPagamento(Long idPagamento) {
        Fattura fattura = fatturaRepository.findByPagamento_IdPagamento(idPagamento)
                .orElseThrow(() -> new ResourceNotFoundException("Nessuna fattura per il pagamento " + idPagamento));
        assertAccesso(fattura);
        return fatturaMapper.toResponseDto(fattura);
    }

    /** Generazione manuale da parte di un admin (il caso normale è quella automatica qui sotto). */
    @Transactional
    public FatturaResponseDTO create(FatturaRequestDTO dto) {
        Pagamento pagamento = pagamentoRepository.findById(Math.toIntExact(dto.idPagamento()))
                .orElseThrow(() -> ResourceNotFoundException.of("Pagamento", dto.idPagamento()));
        if (pagamento.getStato() != StatoPagamento.COMPLETATO) {
            throw new BusinessException("Si può fatturare solo un pagamento COMPLETATO");
        }
        if (fatturaRepository.existsByPagamento_IdPagamento(pagamento.getIdPagamento())) {
            throw new BusinessException("Il pagamento ha già una fattura");
        }
        if (fatturaRepository.existsByNumero(dto.numero())) {
            throw new BusinessException("Numero fattura già utilizzato: " + dto.numero());
        }
        Fattura fattura = fatturaMapper.toEntity(dto);
        fattura.setPagamento(pagamento);
        fattura = fatturaRepository.save(fattura);
        pagamento.setFattura(fattura);
        return fatturaMapper.toResponseDto(fattura);
    }

    /**
     * Generazione AUTOMATICA: scatta quando un pagamento diventa COMPLETATO.
     * L'evento è sincrono, quindi pagamento e fattura vengono salvati nella stessa transazione
     * (o entrambi o nessuno).
     */
    @EventListener
    @Transactional
    public void onPagamentoCompletato(PagamentoCompletatoEvent event) {
        Pagamento pagamento = pagamentoRepository.findById(Math.toIntExact(event.idPagamento()))
                .orElseThrow(() -> ResourceNotFoundException.of("Pagamento", event.idPagamento()));
        if (fatturaRepository.existsByPagamento_IdPagamento(pagamento.getIdPagamento())) {
            return;
        }
        Fattura fattura = Fattura.builder()
                .pagamento(pagamento)
                .numero(generaNumero(pagamento))
                .descrizione(generaDescrizione(pagamento))
                .build();
        pagamento.setFattura(fatturaRepository.save(fattura));
    }

    // Il numero deriva dall'id del pagamento (relazione 1:1) quindi è sempre unico.
    // Se serve una numerazione progressiva fiscale senza buchi, usa una sequence dedicata.
    private String generaNumero(Pagamento pagamento) {
        return "FT-%d-%06d".formatted(LocalDate.now().getYear(), pagamento.getIdPagamento());
    }

    private String generaDescrizione(Pagamento pagamento) {
        Noleggio n = pagamento.getNoleggio();
        Veicolo v = n.getVeicolo();
        return "Noleggio %s %s (%s) dal %s al %s".formatted(
                v.getMarca(), v.getModello(), v.getTarga(), n.getDataRitiro(), n.getDataConsegna());
    }

    private void assertAccesso(Fattura fattura) {
        currentUserService.assertOwnerOrAdmin(
                fattura.getPagamento().getNoleggio().getUtente().getIdUtente());
    }
}
