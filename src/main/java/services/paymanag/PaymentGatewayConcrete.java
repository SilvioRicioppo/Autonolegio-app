package services.paymanag;

import entities.MetodoPagamento;
import entities.StatoPagamento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static entities.MetodoPagamento.CONTANTI;

/**
 * Implementazione FINTA per sviluppo: carte e PayPal vanno a buon fine subito,
 * bonifico e contanti restano IN_ATTESA finché un admin non conferma l'incasso.
 * Sostituiscila con un'implementazione reale (es. Stripe) mantenendo l'interfaccia.
 */
@Component
public class PaymentGatewayConcrete implements PaymentGateway {


    @Override
    public StatoPagamento addebita(BigDecimal importo, MetodoPagamento metodo) {
        return switch (metodo) {
            case BONIFICO, CONTANTI -> StatoPagamento.IN_ATTESA;
            default -> StatoPagamento.COMPLETATO;
        };
    }
}
