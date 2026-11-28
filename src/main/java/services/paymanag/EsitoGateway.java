package services.paymanag;

/**
 * Esito "normalizzato" della chiamata al gateway di pagamento esterno.
 * Il service (PagamentoService) lavora solo su questo record, così
 * l'implementazione concreta (Stripe, PayPal, ecc.) resta isolata
 * dietro GatewayPagamentoClient e può essere sostituita senza toccare
 * la logica di dominio.
 */
public record EsitoGateway(
        boolean successo,
        String idTransazioneEsterna,
        String messaggioErrore
) {
    public static EsitoGateway ok(String idTransazioneEsterna) {
        return new EsitoGateway(true, idTransazioneEsterna, null);
    }

    public static EsitoGateway fallito(String messaggioErrore) {
        return new EsitoGateway(false, null, messaggioErrore);
    }
}
