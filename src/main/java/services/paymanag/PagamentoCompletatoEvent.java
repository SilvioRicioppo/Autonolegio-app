package services.paymanag;

/**
 * Pubblicato da PagamentoService quando un pagamento passa a COMPLETATO.
 * Consumato da FatturaService tramite @TransactionalEventListener(AFTER_COMMIT),
 * così la fattura viene generata solo se la transazione del pagamento è
 * effettivamente andata a buon fine.
 */
public record PagamentoCompletatoEvent(Long idPagamento) {}
