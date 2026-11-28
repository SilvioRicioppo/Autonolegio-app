package services;

import entities.Fattura;
import entities.Pagamento;
import entities.Utente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import repository.FatturaRepository;
import repository.PagamentoRepository;
import services.paymanag.PagamentoCompletatoEvent;
import support.dto.FatturaResponseDTO;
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

    public List<FatturaResponseDTO> findByUtente(Utente utente) {
        return fatturaRepository.findBy().stream()
                .map(fatturaMapper::toResponseDto)
                .toList();
    }

    public FatturaResponseDTO findById(Long id) {
        return fatturaMapper.toResponseDto(getFatturaOrThrow(id));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPagamentoCompletato(PagamentoCompletatoEvent event) {
        generaFattura(event.idPagamento());
    }

    @Transactional
    public FatturaResponseDTO generaFattura(Long idPagamento) {
        Pagamento pagamento = pagamentoRepository.findById(idPagamento)
                .orElseThrow(() -> ResourceNotFoundException.of("Pagamento", idPagamento));

        // Idempotenza: se per qualche motivo il listener viene invocato due
        // volte (es. retry), evita di generare fatture duplicate.
        fatturaRepository.findByPagamento(pagamento).ifPresent(f -> {
            throw new IllegalStateException(
                    "Esiste già una fattura per il pagamento " + idPagamento);
        });

        Fattura fattura = new Fattura();
        fattura.setPagamento(pagamento);
        fattura.setNumero(generaNumeroFattura());
        fattura.setDataEmissione(LocalDate.now());
        fattura.setImporto(pagamento.getImporto());

        Fattura salvata = fatturaRepository.save(fattura);
        return fatturaMapper.toResponseDto(salvata);
    }

    /**
     * ASSUNZIONE: numerazione progressiva semplice. In produzione va gestita
     * con un contatore atomico/sequence dedicato (per evitare collisioni sotto
     * concorrenza) e secondo le regole fiscali applicabili (es. reset annuale).
     */
    private String generaNumeroFattura() {
        long progressivo = fatturaRepository.count() + 1;
        return "FT-%d-%06d".formatted(LocalDate.now().getYear(), progressivo);
    }

    private Fattura getFatturaOrThrow(Long id) {
        return fatturaRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Fattura", id));
    }
}
