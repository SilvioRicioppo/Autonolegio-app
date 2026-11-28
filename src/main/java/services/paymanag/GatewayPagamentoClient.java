package services.paymanag;


import entities.MetodoPagamento;

/**
 * Astrazione verso il gateway di pagamento esterno (Stripe, PayPal, ecc.).
 * PagamentoService dipende solo da questa interfaccia: l'implementazione
 * concreta va iniettata come bean Spring (@Service/@Component) in base
 * al provider scelto.
 *
 * ASSUNZIONE: MetodoPagamento è un value object/DTO con i dati necessari
 * (es. token della carta generato lato client, mai il PAN in chiaro).
 * Non deve mai contenere dati di carta grezzi lato server: l'integrazione
 * corretta con Stripe usa un token/PaymentMethod id generato dal client SDK.
 */
public interface GatewayPagamentoClient {

    /**
     * Esegue l'addebito. Non deve lanciare eccezioni per un rifiuto "normale"
     * del pagamento (fondi insufficienti, carta rifiutata): quello è un esito
     * FALLITO con messaggio, non un'eccezione. Le eccezioni sono riservate a
     * errori di comunicazione/infrastruttura verso il gateway (timeout, 5xx).
     */
    EsitoGateway addebita(Double importo, MetodoPagamento metodoPagamento);
}
